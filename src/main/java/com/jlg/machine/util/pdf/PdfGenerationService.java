package com.jlg.machine.util.pdf;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.StringReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;

import javax.xml.transform.Result;
import javax.xml.transform.Source;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerException;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.sax.SAXResult;
import javax.xml.transform.stream.StreamSource;

import org.apache.fop.apps.FOPException;
import org.apache.fop.apps.FOUserAgent;
import org.apache.fop.apps.Fop;
import org.apache.fop.apps.FopFactory;
import org.apache.fop.apps.MimeConstants;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.util.FileCopyUtils;
import org.xml.sax.SAXException;

import jakarta.annotation.PostConstruct;

@Service
public class PdfGenerationService {
	
	private static final Logger LOG = LoggerFactory.getLogger(PdfGenerationService.class);
	@Value("classpath:mpdi_pdf.xsl")
    private Resource fileResource;
	private String fileContent; 
    
	@Deprecated
    public File createPdfFile(String xmlDataFile, String customerAssetNumber, String serialNumber, String modelName) throws IOException, SAXException, TransformerException {
        File tempFile = new File("src/main/resources/pdf/"+customerAssetNumber+"_"+serialNumber+"_"+modelName+".pdf"); //File.createTempFile(customerAssetNumber+"_"+serialNumber+"_"+modelName, ".pdf");
        tempFile.deleteOnExit();
        //try {
            File xsltFile = new File("src/main/resources/mpdi_pdf.xsl");

            FopFactory fopFactory = FopFactory.newInstance(new File(".").toURI());
            FOUserAgent foUserAgent = fopFactory.newFOUserAgent();
            
            try (OutputStream out = new FileOutputStream(tempFile)) {
                Fop fop = fopFactory.newFop(MimeConstants.MIME_PDF, foUserAgent, out);

                TransformerFactory factory = TransformerFactory.newInstance();
                Transformer transformer = factory.newTransformer(new StreamSource(xsltFile));                
                Source xmlSource = new StreamSource(new StringReader(xmlDataFile)); //new StreamSource(xmlFile);//
                Result res = new SAXResult(fop.getDefaultHandler());

                transformer.transform(xmlSource, res);
               /* 
                byte[] byteArray = new byte[(int) tempFile.length()];
                try (FileInputStream inputStream = new FileInputStream(tempFile)) {
                    inputStream.read(byteArray);
                }
                return byteArray;
                */
                return tempFile;
            } catch (TransformerException e) {
                throw new RuntimeException(e);
            }
        //} finally {
        //    tempFile.delete();
        //}
    }
    
    public byte[] createPdfFileFromMemory(String xmlDataFile) throws FOPException, TransformerException, FileNotFoundException
    {
    	// Initialize FOP objects
    	LOG.info("Calling createPdfFileFromMemory...");
        FopFactory fopFactory = FopFactory.newInstance(new File(".").toURI());
        FOUserAgent foUserAgent = fopFactory.newFOUserAgent();
        ByteArrayOutputStream outStream = new ByteArrayOutputStream();

        // Construct FOP instance
        Fop fop = fopFactory.newFop(MimeConstants.MIME_PDF, foUserAgent, outStream);

        // Setup XSLT transformation
        TransformerFactory factory = TransformerFactory.newInstance();
        Transformer transformer = factory.newTransformer(new StreamSource(new StringReader(getXSLContent())));  
        Source xmlSource = new StreamSource(new StringReader(xmlDataFile));
        Result res = new SAXResult(fop.getDefaultHandler());

        // Execute transformation
        transformer.transform(xmlSource, res);

        LOG.info("Created file in memory about to return it.");
        // Get PDF content as byte array
        return outStream.toByteArray();
    }
    
    @PostConstruct
    public void loadXSLFile() {
         try (InputStreamReader reader = new InputStreamReader(fileResource.getInputStream(), StandardCharsets.UTF_8)) {
            fileContent = FileCopyUtils.copyToString(reader);
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to read file", e);
        }
    }
    
    public String getXSLContent() {
        return fileContent;
    }
}
