package com.app.barsys.otamodule.data

import android.content.Context
import android.net.Uri
import android.widget.Toast
import com.app.barsys.R
import com.app.barsys.otamodule.app.ForegroundService
import com.app.barsys.otamodule.app.byteArrayOfInts
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.IOException

class OTAUploadCode {

    var startOta = 0L
    var start = 0L
    val UPDATE_FILE = "update.bin"
    val PART = 16384
    var mtu = 500

    fun performCode(context: Context) {

        startOta = System.currentTimeMillis()
        clearData(context)
        val parts = generate(context)
        ForegroundService.parts = parts
        if (ForegroundService().sendData(byteArrayOfInts(0xFD))) {
            // Toast.makeText(context, "Uploading file", Toast.LENGTH_SHORT).show()

            val len = File(context.cacheDir, UPDATE_FILE).length()
            ForegroundService().sendData(
                byteArrayOfInts(
                    0xFE,
                    ((len shr 24) and 0xFF).toInt(),
                    ((len shr 16) and 0xFF).toInt(),
                    ((len shr 8) and 0xFF).toInt(),
                    ((len) and 0xFF).toInt()
                )
            )

            ForegroundService().sendData(
                byteArrayOfInts(
                    0xFF,
                    parts / 256,
                    parts % 256,
                    mtu / 256,
                    mtu % 256
                )
            )
            //FG().sendData(this, 0)
            start = System.currentTimeMillis()
            //
        } else {
            Toast.makeText(
                context,
                context.resources.getString(R.string.str_device_not_connected),
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    @Throws(IOException::class)
    fun clearData(context: Context) {
        val directory = context.cacheDir
        if (!directory.exists()) {
            directory.mkdirs()
        }
        val upload = File(directory, "data")
        if (upload.exists()) {
            upload.deleteRecursively()
        }
    }

    @Throws(IOException::class)
    fun generate(context: Context): Int {
        val bytes = File(context.cacheDir, "update.bin").readBytes()
        val s = bytes.size / PART

        for (x in 0 until s) {
            val data = ByteArray(PART)
            for (y in 0 until PART) {
                data[y] = bytes[(x * PART) + y]
            }
            saveData(data, x, context)

        }
        if (bytes.size % PART != 0) {
            val data = ByteArray(bytes.size % PART)
            for (y in 0 until bytes.size % PART) {
                data[y] = bytes[(s * PART) + y]
            }
            saveData(data, s, context)
        }
        return if (bytes.size % PART == 0) {
            (bytes.size / PART)
        } else {
            (bytes.size / PART) + 1
        }
    }

    @Throws(IOException::class)
    fun saveData(byteArray: ByteArray, pos: Int, context: Context) {
        val directory = context.cacheDir
        if (!directory.exists()) {
            directory.mkdirs()
        }
        val upload = File(directory, "data")
        if (!upload.exists()) {
            upload.mkdirs()
        }
        val data = File(upload, "data$pos.bin")
        val fos = FileOutputStream(data, true)
        fos.write(byteArray)
        fos.flush()
        fos.close()

    }


    fun setSampleInoFile(context: Context) {
        val resources = context.resources
        val inputStream1 = resources.openRawResource(R.raw.ota_ino)

        var file: File? = null
        try {
            file = File.createTempFile("ota_ino", ".bin", context.cacheDir)
            if (file.exists()) {
                file.delete()
            }
            val outputStream = FileOutputStream(file)
            val buffer = ByteArray(1024)
            var read: Int
            while (inputStream1.read(buffer).also { read = it } != -1) {
                outputStream.write(buffer, 0, read)
            }
            outputStream.close()
            inputStream1.close()
        } catch (e: IOException) {
            e.printStackTrace()
        }
        saveFile(file, null, context)
    }

    @Throws(IOException::class)
    fun saveFile(src: File?, uri: Uri?, context: Context) {

        val directory = context.cacheDir
        if (!directory.exists()) {
            directory.mkdirs()
        }

        val dst = File(directory, UPDATE_FILE)
        if (dst.exists()) {
            dst.delete()

        }
        if (src != null) {
            val info = File(directory, "info.txt")
            info.writeText(src.name)

            FileInputStream(src).use { `in` ->
                FileOutputStream(dst).use { out ->
                    // Transfer bytes from in to out
                    val buf = ByteArray(1024)
                    var len: Int
                    while (`in`.read(buf).also { len = it } > 0) {
                        out.write(buf, 0, len)
                    }
                }
            }
            val fos = FileOutputStream(dst, true)
            fos.flush()
            fos.close()
        }
        if (uri != null) {
            val info = File(directory, "info.txt")
            info.writeText("firmware.bin")

            context.contentResolver.openInputStream(uri).use { `in` ->
                FileOutputStream(dst).use { out ->
                    // Transfer bytes from in to out
                    val buf = ByteArray(1024)
                    var len: Int
                    while (`in`!!.read(buf).also { len = it } > 0) {
                        out.write(buf, 0, len)
                    }
                }
            }
            val fos = FileOutputStream(dst, true)
            fos.flush()
            fos.close()
        }
    }
}