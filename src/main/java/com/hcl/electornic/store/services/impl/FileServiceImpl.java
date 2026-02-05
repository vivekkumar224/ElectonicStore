package com.hcl.electornic.store.services.impl;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.hcl.electornic.store.exceptions.BadAPIRequestException;
import com.hcl.electornic.store.services.FileService;
@Service
public class FileServiceImpl implements FileService {
	
	private Logger logger=LoggerFactory.getLogger(FileServiceImpl.class);

	@Override
	public String uploadImage(MultipartFile file, String path) throws IOException {
		// TODO Auto-generated method stub
		
		String originalFilename = file.getOriginalFilename();
		logger.info("fileName: {}", originalFilename);
		String filename=UUID.randomUUID().toString();
		String extension=originalFilename.substring(originalFilename.lastIndexOf("."));
		logger.info(extension);
		String newFileName=filename+extension;
		logger.info(newFileName);
		String fullpathWithFileName=path+File.separator+newFileName;
		logger.info(fullpathWithFileName);
		
		if(extension.equalsIgnoreCase(".png")|| extension.equalsIgnoreCase(".jpg")||extension.equalsIgnoreCase(".jpeg"))
		{
			File folder=new File(path);
			if(!folder.exists())
			{
				folder.mkdirs();
			}
			else
			{
				Files.copy(file.getInputStream(), Paths.get(fullpathWithFileName));
			}
		}
		else
		{
			throw new BadAPIRequestException("File with this"+extension+"not allowed");
			
		}
		return newFileName;
	}

	@Override
	public InputStream getResource(String path, String name) throws FileNotFoundException {
		// TODO Auto-generated method stub
		String fullPath=path+File.separator+name;
		InputStream inputStream=new FileInputStream(fullPath);
		return inputStream;
	}

}
