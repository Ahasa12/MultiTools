package com.example.tool.utils;
import java.io.ByteArrayInputStream;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;

public class CompressionUtils {
    
    public static byte[] compressBitmap(Bitmap bitmap, Bitmap.CompressFormat format, int quality) {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        bitmap.compress(format, quality, baos);
        return baos.toByteArray();
    }
    
    public static Bitmap decompressToBitmap(byte[] data) {
        return BitmapFactory.decodeByteArray(data, 0, data.length);
    }
    
    public static byte[] gzipCompress(byte[] data) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        GZIPOutputStream gzip = new GZIPOutputStream(baos);
        gzip.write(data);
        gzip.close();
        return baos.toByteArray();
    }
    
    public static byte[] gzipDecompress(byte[] data) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        GZIPInputStream gzip = new GZIPInputStream(new ByteArrayInputStream(data));
        byte[] buffer = new byte[1024];
        int bytesRead;
        while ((bytesRead = gzip.read(buffer)) != -1) {
            baos.write(buffer, 0, bytesRead);
        }
        gzip.close();
        return baos.toByteArray();
    }
    
    public static void zipFile(File input, File output) throws IOException {
        FileOutputStream fos = new FileOutputStream(output);
        ZipOutputStream zos = new ZipOutputStream(fos);
        
        ZipEntry entry = new ZipEntry(input.getName());
        zos.putNextEntry(entry);
        
        FileInputStream fis = new FileInputStream(input);
        byte[] buffer = new byte[1024];
        int bytesRead;
        while ((bytesRead = fis.read(buffer)) != -1) {
            zos.write(buffer, 0, bytesRead);
        }
        
        fis.close();
        zos.closeEntry();
        zos.close();
        fos.close();
    }
    
    public static void unzipFile(File zip, File outputDir) throws IOException {
        FileInputStream fis = new FileInputStream(zip);
        ZipInputStream zis = new ZipInputStream(fis);
        
        ZipEntry entry;
        byte[] buffer = new byte[1024];
        
        while ((entry = zis.getNextEntry()) != null) {
            File outputFile = new File(outputDir, entry.getName());
            FileOutputStream fos = new FileOutputStream(outputFile);
            
            int bytesRead;
            while ((bytesRead = zis.read(buffer)) != -1) {
                fos.write(buffer, 0, bytesRead);
            }
            
            fos.close();
        }
        
        zis.close();
        fis.close();
    }
}








