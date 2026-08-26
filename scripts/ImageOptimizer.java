import javax.imageio.IIOImage;
import javax.imageio.ImageIO;
import javax.imageio.ImageWriteParam;
import javax.imageio.ImageWriter;
import javax.imageio.stream.FileImageOutputStream;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.Iterator;

/**
 * Glim Focus · artwork 素材优化工具（跨平台：Windows / macOS 均可运行）
 *
 * 用法：
 *   java scripts/ImageOptimizer.java <输入目录> <输出目录> [最长边像素=2048] [JPEG质量=0.82]
 *
 * 作用：将 7~10MB 大图 JPG 缩放 + 压缩为适合 App 内展示的体积（目标 <500KB/张），
 * 输出目录保留原文件名。生成的资源由管线脚本拷贝进 composeResources。
 */
public class ImageOptimizer {

    public static void main(String[] args) throws Exception {
        if (args.length < 2) {
            System.err.println("用法: java ImageOptimizer.java <输入目录> <输出目录> [maxSize=2048] [quality=0.82]");
            System.exit(1);
        }
        File inDir = new File(args[0]);
        File outDir = new File(args[1]);
        int maxSize = args.length > 2 ? Integer.parseInt(args[2]) : 2048;
        float quality = args.length > 3 ? Float.parseFloat(args[3]) : 0.82f;
        if (!inDir.isDirectory()) {
            System.err.println("输入目录不存在: " + inDir);
            System.exit(1);
        }
        if (!outDir.exists() && !outDir.mkdirs()) {
            System.err.println("无法创建输出目录: " + outDir);
            System.exit(1);
        }

        File[] inputs = inDir.listFiles((d, n) -> n.toLowerCase().endsWith(".jpg") || n.toLowerCase().endsWith(".jpeg"));
        if (inputs == null || inputs.length == 0) {
            System.err.println("输入目录中没有 JPG 文件");
            System.exit(1);
        }

        long totalIn = 0, totalOut = 0;
        for (File src : inputs) {
            BufferedImage img = ImageIO.read(src);
            if (img == null) {
                System.err.println("跳过（无法读取）: " + src.getName());
                continue;
            }
            int w = img.getWidth(), h = img.getHeight();
            double scale = Math.min(1.0, (double) maxSize / Math.max(w, h));
            int nw = Math.max(1, (int) Math.round(w * scale));
            int nh = Math.max(1, (int) Math.round(h * scale));

            BufferedImage out = new BufferedImage(nw, nh, BufferedImage.TYPE_INT_RGB);
            Graphics2D g = out.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            g.drawImage(img, 0, 0, nw, nh, null);
            g.dispose();

            File dst = new File(outDir, src.getName().toLowerCase().replace(".jpeg", ".jpg"));
            writeJpeg(out, dst, quality);

            long inSize = src.length(), outSize = dst.length();
            totalIn += inSize;
            totalOut += outSize;
            System.out.printf("%-40s %6d×%-6d -> %5d×%-5d  %6.1fKB -> %6.1fKB (%.0f%%)%n",
                    src.getName(), w, h, nw, nh, inSize / 1024.0, outSize / 1024.0, 100.0 * outSize / inSize);
        }
        System.out.printf("合计: %d 张, %.1fMB -> %.1fMB%n", inputs.length, totalIn / 1048576.0, totalOut / 1048576.0);
    }

    private static void writeJpeg(BufferedImage img, File dst, float quality) throws Exception {
        Iterator<ImageWriter> writers = ImageIO.getImageWritersByFormatName("jpeg");
        if (!writers.hasNext()) throw new IllegalStateException("无 JPEG 编码器");
        ImageWriter writer = writers.next();
        ImageWriteParam param = writer.getDefaultWriteParam();
        param.setCompressionMode(ImageWriteParam.MODE_EXPLICIT);
        param.setCompressionQuality(quality);
        try (FileImageOutputStream out = new FileImageOutputStream(dst)) {
            writer.setOutput(out);
            writer.write(null, new IIOImage(img, null, null), param);
        } finally {
            writer.dispose();
        }
    }
}
