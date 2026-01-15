package mikhail.shell.test.files

import mikhail.shell.test.common.FileError
import mikhail.shell.test.common.Result
import org.apache.commons.imaging.Imaging
import ws.schild.jave.MultimediaObject
import java.io.File

interface FileValidator {
    fun validate(file: File): Result<Unit, FileError>
}

class Jave2VideoValidator : FileValidator {
    override fun validate(file: File): Result<Unit, FileError> {
        val allowedExtensions = mapOf(
            "mp4" to listOf("mp4", "m4v", "mov"),
            "mov" to listOf("mov", "mp4", "m4v"),
            "mkv" to listOf("mkv", "mk3d", "mka"),
            "webm" to listOf("webm"),
            "avi" to listOf("avi"),
            "flv" to listOf("flv"),
            "3gp" to listOf("3gp"),
            "mpeg" to listOf("mpeg", "mpg")
        )
        return try {
            val media = MultimediaObject(file)
            val info = media.info
            val extension = file.extension.lowercase()
            if (
                info?.video != null
                && info.video.size.width > 0
                && info.video.size.height > 0
                && info.video.frameRate * (info.duration / 1000f) >= 1
                && allowedExtensions[info.format.lowercase()]?.contains(extension) == true
            ) {
                Result.Success(Unit)
            } else {
                Result.Failure(FileError.NOT_VALID)
            }
        } catch (_: Exception) {
            Result.Failure(FileError.NOT_VALID)
        }
    }
}

class ImagingValidator : FileValidator {
    override fun validate(file: File): Result<Unit, FileError> {
        val allowedExtensions = mapOf(
            "jpeg" to listOf("jpg", "jpeg"),
            "png" to listOf("png"),
            "gif" to listOf("gif"),
            "bmp" to listOf("bmp"),
            "tiff" to listOf("tif", "tiff"),
            "webp" to listOf("webp"),
            "avif" to listOf("avif")
        )
        return try {
            val extension = file.extension.lowercase()
            val info = Imaging.getImageInfo(file)
            if (
                info != null
                && info.width > 0
                && info.height > 0
                && allowedExtensions[info.formatName?.lowercase()]?.contains(extension) == true
            ) {
                Result.Success(Unit)
            } else {
                Result.Failure(FileError.NOT_VALID)
            }
            Result.Success(Unit)
        } catch (_: Exception) {
            Result.Failure(FileError.NOT_VALID)
        }
    }
}

class FfmpegVideoValidator(private val ffmpegPath: String) : FileValidator {
    override fun validate(file: File): Result<Unit, FileError> {
        return validate(
            file,
            "-v", "error",
            "-select_streams", "v:0",
            "-show_entries",
            "stream=width,height,codec_type,nb_read_frames",
            "format=duration,format_name",
            "-of", "default=noprint_wrappers=1"
        )
    }

    private fun validate(file: File, vararg args: String): Result<Unit, FileError> {
        val builder = ProcessBuilder(
            "$ffmpegPath/bin/ffprobe", *args, file.path
        ).redirectErrorStream(true)
        val process = builder.start()
        val statusCode = process.waitFor()
        if (statusCode != 0) {
            return Result.Failure(FileError.NOT_VALID)
        }
        val output = process.inputReader().use {
            it.readAllLines().filterNotNull().associate {
                val (key, value) = it.split("=", limit = 2)
                key to value
            }
        }
        val width = output["width"]?.toIntOrNull() ?: 0
        val height = output["height"]?.toIntOrNull() ?: 0
        val framesCount = output["nb_read_frames"]?.toLongOrNull() ?: 0
        val codecType = output["codec_type"] ?: ""
        val formatName = output["format_name"] ?: ""
        val extension = file.extension.lowercase()

        return if (
            width > 0
            && height > 0
            && framesCount > 1L
            && codecType == "video"
            && formatName.split(",").contains(extension)
        ) {
            Result.Success(Unit)
        } else {
            Result.Failure(FileError.NOT_VALID)
        }
    }
}

fun FileValidator.validate(file: String): Result<Unit, FileError> {
    return validate(File(file))
}