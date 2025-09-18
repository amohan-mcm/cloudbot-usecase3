import org.jcodec.api.FrameGrab;
import org.jcodec.api.JCodecException;
import org.jcodec.common.io.NIOUtils;
import org.jcodec.common.io.SeekableByteChannel;   // JCodec’s SeekableByteChannel
import org.jcodec.common.model.Picture;
import org.jcodec.scale.AWTUtil;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

public class VideoAnalyzer {

    // Compute average brightness of a frame
    public static double getAverageBrightness(BufferedImage img) {
        long sum = 0;
        int count = 0;

        for (int y = 0; y < img.getHeight(); y++) {
            for (int x = 0; x < img.getWidth(); x++) {
                int rgb = img.getRGB(x, y);
                int r = (rgb >> 16) & 0xff;
                int g = (rgb >> 8) & 0xff;
                int b = rgb & 0xff;
                int gray = (r + g + b) / 3;
                sum += gray;
                count++;
            }
        }
        return sum / (double) count;
    }

    public static void main(String[] args) throws IOException, JCodecException {
        if (args.length < 2) {
            System.out.println("Usage: java VideoAnalyzer <input> <output>");
            return;
        }

        // Get the directory of the current running class (VideoAnalyzer)
        String basePath = System.getProperty("user.dir");

        // Append input and output arguments
        String varInput = basePath + File.separator + args[0];
        String varOutput = basePath + File.separator + args[1];
        


        // Print results
        //System.out.println("Input Path: " + varInput);
        //System.out.println("Output Path: " + varOutput);


        File videoFile = new File(varInput);
        SeekableByteChannel channel = null;

        try {
            // Open video file
            channel = NIOUtils.readableChannel(videoFile);

            FrameGrab grab = FrameGrab.createFrameGrab(channel);

            int frameNumber = 0;
            int savedFrameCount = 0;

            Picture picture;
            while (null != (picture = grab.getNativeFrame())) {
                frameNumber++;

                // Extract every 10th frame
                if (frameNumber % 10 == 0) {
                    BufferedImage bufferedImage = AWTUtil.toBufferedImage(picture);

                    // Save frame as PNG
                    File outputFile = new File(varOutput + "frame_" + savedFrameCount + ".png");
                    ImageIO.write(bufferedImage, "png", outputFile);

                    // Analyze frame
                    double brightness = getAverageBrightness(bufferedImage);
                    System.out.printf("Frame %d saved. Avg brightness: %.2f%n", frameNumber, brightness);

                    savedFrameCount++;
                }
            }

            System.out.println("Extraction complete. Total frames saved: " + savedFrameCount);

        } finally {
            if (channel != null) {
                channel.close();
            }
        }
    }
}
