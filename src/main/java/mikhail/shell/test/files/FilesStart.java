package mikhail.shell.test.files;

import kotlin.Unit;
import mikhail.shell.test.common.FileError;
import mikhail.shell.test.common.Result;
import mikhail.shell.test.common.ResultKt;
import org.apache.commons.imaging.Imaging;

import java.io.File;
import java.time.Duration;
import java.time.Instant;

public class FilesStart {
    static void main(final String[] args) {
        if (args.length == 0) {
            System.out.println("Provide file path");
            return;
        }
        final String filePath = args[args.length - 1];
        final File file = new File(filePath);

        final Instant imageStart = Instant.now();
        final FileValidator videoValidator = new Jave2VideoValidator();
        if (videoValidator.validate(file) instanceof Result.Success<?>) {
            System.out.println("The file is a video.");
        } else {
            System.out.println("The file is not a video.");
        }
        final Instant imageEnd = Instant.now();
        final long imageDuration = Duration.between(imageStart, imageEnd).toMillis();
        System.out.println("File was being checked for " + imageDuration + " ms.");

        final Instant videoStart = Instant.now();
        final FileValidator imageValidator = new ImagingValidator();
        if (imageValidator.validate(file) instanceof Result.Success<?>) {
            System.out.println("The file is an image.");
        } else {
            System.out.println("The file is not an image.");
        }
        final Instant videoEnd = Instant.now();
        final long videoDuration = Duration.between(videoStart, videoEnd).toMillis();
        System.out.println("File was being checked for " + videoDuration + " ms.");
    }
}
