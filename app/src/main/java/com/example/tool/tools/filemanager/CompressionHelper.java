package com.example.tool.tools.filemanager;

import android.content.Context;
import android.net.Uri;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;
import org.apache.commons.compress.archivers.tar.TarArchiveEntry;
import org.apache.commons.compress.archivers.tar.TarArchiveInputStream;
import org.apache.commons.compress.archivers.tar.TarArchiveOutputStream;
import org.apache.commons.compress.compressors.gzip.GzipCompressorInputStream;
import org.apache.commons.compress.compressors.gzip.GzipCompressorOutputStream;

public class CompressionHelper {
    
    private Context context;
    
    public CompressionHelper(Context context) {
        this.context = context;
    }
    
    public boolean createZip(String zipFilePath, List<String> filesToCompress) {
        try {
            FileOutputStream fos = new FileOutputStream(zipFilePath);
            ZipOutputStream zos = new ZipOutputStream(fos);
            
            byte[] buffer = new byte[8192];
            
            for (String filePath : filesToCompress) {
                File file = new File(filePath);
                FileInputStream fis = new FileInputStream(file);
                
                ZipEntry zipEntry = new ZipEntry(file.getName());
                zos.putNextEntry(zipEntry);
                
                int bytesRead;
                while ((bytesRead = fis.read(buffer)) != -1) {
                    zos.write(buffer, 0, bytesRead);
                }
                
                fis.close();
                zos.closeEntry();
            }
            
            zos.close();
            fos.close();
            return true;
            
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public boolean extractZip(String zipFilePath, String destinationDir) {
        try {
            File destDir = new File(destinationDir);
            if (!destDir.exists()) {
                destDir.mkdirs();
            }
            
            FileInputStream fis = new FileInputStream(zipFilePath);
            ZipInputStream zis = new ZipInputStream(fis);
            
            byte[] buffer = new byte[8192];
            ZipEntry zipEntry = zis.getNextEntry();
            
            while (zipEntry != null) {
                File newFile = new File(destinationDir, zipEntry.getName());
                
                if (zipEntry.isDirectory()) {
                    newFile.mkdirs();
                } else {
                    FileOutputStream fos = new FileOutputStream(newFile);
                    int bytesRead;
                    while ((bytesRead = zis.read(buffer)) != -1) {
                        fos.write(buffer, 0, bytesRead);
                    }
                    fos.close();
                }
                
                zipEntry = zis.getNextEntry();
            }
            
            zis.closeEntry();
            zis.close();
            fis.close();
            return true;
            
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public boolean createTar(String tarFilePath, List<String> filesToCompress) {
        try {
            FileOutputStream fos = new FileOutputStream(tarFilePath);
            TarArchiveOutputStream tos = new TarArchiveOutputStream(fos);
            
            for (String filePath : filesToCompress) {
                File file = new File(filePath);
                FileInputStream fis = new FileInputStream(file);
                
                TarArchiveEntry entry = new TarArchiveEntry(file, file.getName());
                tos.putArchiveEntry(entry);
                
                byte[] buffer = new byte[8192];
                int bytesRead;
                while ((bytesRead = fis.read(buffer)) != -1) {
                    tos.write(buffer, 0, bytesRead);
                }
                
                fis.close();
                tos.closeArchiveEntry();
            }
            
            tos.close();
            fos.close();
            return true;
            
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public boolean extractTar(String tarFilePath, String destinationDir) {
        try {
            FileInputStream fis = new FileInputStream(tarFilePath);
            TarArchiveInputStream tis = new TarArchiveInputStream(fis);
            
            TarArchiveEntry entry;
            byte[] buffer = new byte[8192];
            
            while ((entry = tis.getNextTarEntry()) != null) {
                File newFile = new File(destinationDir, entry.getName());
                
                if (entry.isDirectory()) {
                    newFile.mkdirs();
                } else {
                    FileOutputStream fos = new FileOutputStream(newFile);
                    int bytesRead;
                    while ((bytesRead = tis.read(buffer)) != -1) {
                        fos.write(buffer, 0, bytesRead);
                    }
                    fos.close();
                }
            }
            
            tis.close();
            fis.close();
            return true;
            
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public boolean createTarGz(String tarGzFilePath, List<String> filesToCompress) {
        try {
            FileOutputStream fos = new FileOutputStream(tarGzFilePath);
            GzipCompressorOutputStream gzos = new GzipCompressorOutputStream(fos);
            TarArchiveOutputStream tos = new TarArchiveOutputStream(gzos);
            
            for (String filePath : filesToCompress) {
                File file = new File(filePath);
                FileInputStream fis = new FileInputStream(file);
                
                TarArchiveEntry entry = new TarArchiveEntry(file, file.getName());
                tos.putArchiveEntry(entry);
                
                byte[] buffer = new byte[8192];
                int bytesRead;
                while ((bytesRead = fis.read(buffer)) != -1) {
                    tos.write(buffer, 0, bytesRead);
                }
                
                fis.close();
                tos.closeArchiveEntry();
            }
            
            tos.close();
            gzos.close();
            fos.close();
            return true;
            
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public boolean extractTarGz(String tarGzFilePath, String destinationDir) {
        try {
            FileInputStream fis = new FileInputStream(tarGzFilePath);
            GzipCompressorInputStream gzis = new GzipCompressorInputStream(fis);
            TarArchiveInputStream tis = new TarArchiveInputStream(gzis);
            
            TarArchiveEntry entry;
            byte[] buffer = new byte[8192];
            
            while ((entry = tis.getNextTarEntry()) != null) {
                File newFile = new File(destinationDir, entry.getName());
                
                if (entry.isDirectory()) {
                    newFile.mkdirs();
                } else {
                    FileOutputStream fos = new FileOutputStream(newFile);
                    int bytesRead;
                    while ((bytesRead = tis.read(buffer)) != -1) {
                        fos.write(buffer, 0, bytesRead);
                    }
                    fos.close();
                }
            }
            
            tis.close();
            gzis.close();
            fis.close();
            return true;
            
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public boolean create7z(String sevenZFilePath, List<String> filesToCompress) {
        // 7z compression requires additional library (sevenzipjbinding)
        return false;
    }
    
    public interface CompressionCallback {
        void onProgress(int progress);
        void onComplete(String outputPath);
        void onError(String error);
    }
}









