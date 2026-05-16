package com.example.tool.tools.converters;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.media.MediaMetadataRetriever;
import android.media.MediaScannerConnection;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;

import org.apache.poi.xwpf.extractor.XWPFWordExtractor;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import com.itextpdf.text.Document;
import com.itextpdf.text.Image;
import com.itextpdf.text.pdf.PdfWriter;

public class FileConverter {
    
    private Context context;
    
    public FileConverter(Context context) {
        this.context = context;
    }
    
    public boolean convertImageToPDF(String imagePath, String pdfPath) {
        try {
            Document document = new Document();
            PdfWriter.getInstance(document, new FileOutputStream(pdfPath));
            document.open();
            
            Image image = Image.getInstance(imagePath);
            image.setAlignment(Image.ALIGN_CENTER);
            document.add(image);
            
            document.close();
            scanFile(pdfPath);
            return true;
            
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public boolean convertPDFToImage(String pdfPath, String imagePath, int pageNumber) {
        // Requires PDF library with rendering capabilities
        return false;
    }
    
    public boolean convertDocToPDF(String docPath, String pdfPath) {
        try {
            FileInputStream fis = new FileInputStream(docPath);
            throw new UnsupportedOperationException("DOC not supported");
            
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public boolean convertDocxToPDF(String docxPath, String pdfPath) {
        try {
            FileInputStream fis = new FileInputStream(docxPath);
            XWPFDocument docx = new XWPFDocument(fis);
            XWPFWordExtractor extractor = new XWPFWordExtractor(docx);
            String text = extractor.getText();
            
            Document document = new Document();
            PdfWriter.getInstance(document, new FileOutputStream(pdfPath));
            document.open();
            document.add(new com.itextpdf.text.Paragraph(text));
            document.close();
            
            fis.close();
            scanFile(pdfPath);
            return true;
            
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public boolean convertImageToJPG(String imagePath, String jpgPath) {
        try {
            Bitmap bitmap = BitmapFactory.decodeFile(imagePath);
            FileOutputStream fos = new FileOutputStream(jpgPath);
            bitmap.compress(Bitmap.CompressFormat.JPEG, 90, fos);
            fos.close();
            scanFile(jpgPath);
            return true;
            
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public boolean convertImageToPNG(String imagePath, String pngPath) {
        try {
            Bitmap bitmap = BitmapFactory.decodeFile(imagePath);
            FileOutputStream fos = new FileOutputStream(pngPath);
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, fos);
            fos.close();
            scanFile(pngPath);
            return true;
            
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public boolean convertVideoToAudio(String videoPath, String audioPath) {
        MediaMetadataRetriever retriever = new MediaMetadataRetriever();
        try {
            retriever.setDataSource(videoPath);
            // Extract audio track
            // Requires FFmpeg or similar library
            return false;
            
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        } finally {
            try{retriever.release();}catch(Exception e2){}
        }
    }
    
    public boolean convertTextToPDF(String textPath, String pdfPath) {
        try {
            FileInputStream fis = new FileInputStream(textPath);
            byte[] data = new byte[fis.available()];
            fis.read(data);
            String text = new String(data);
            
            Document document = new Document();
            PdfWriter.getInstance(document, new FileOutputStream(pdfPath));
            document.open();
            document.add(new com.itextpdf.text.Paragraph(text));
            document.close();
            
            fis.close();
            scanFile(pdfPath);
            return true;
            
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public boolean convertHTMLToPDF(String htmlPath, String pdfPath) {
        // Requires HTML to PDF library
        return false;
    }
    
    public boolean convertExcelToCSV(String excelPath, String csvPath) {
        // Requires Apache POI
        return false;
    }
    
    private void scanFile(String path) {
        MediaScannerConnection.scanFile(context,
            new String[]{path},
            null,
            (path1, uri) -> {});
    }
    
    public interface ConversionCallback {
        void onSuccess(String outputPath);
        void onError(String error);
    }
}











