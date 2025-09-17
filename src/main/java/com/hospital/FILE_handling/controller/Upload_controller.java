package com.hospital.FILE_handling.controller;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.InputStreamReader;

import java.util.Arrays;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.http.MediaType;
import org.springframework.web.multipart.MultipartFile;

import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class Upload_controller {

    @RequestMapping(value = "/upload", method = RequestMethod.POST)
    public String upload_file(@RequestParam("file") MultipartFile file) {
        String file_path = System.getProperty("user.dir") + "/uploads" + File.separator + file.getOriginalFilename()
                + System.currentTimeMillis();
        String file_upload_status = null;
        try {
            FileOutputStream fout = new FileOutputStream(file_path);// in that file_path file is upload
            fout.write(file.getBytes());
            fout.close();
            file_upload_status = "file upload successfully";
        } catch (Exception e) {
            e.printStackTrace();
            file_upload_status = "unable to upload" + e;
        }
        return file_upload_status;
    }

    @RequestMapping(value = "/files", method = RequestMethod.GET)
    public String[] getfiles() {
        String file_path = System.getProperty("user.dir") + "/uploads";
        File directory = new File(file_path);
        String[] file_names = directory.list();
        return file_names;
    }

    @RequestMapping(value = "/files/{path:.+}", method = RequestMethod.GET)
    public String[] getfilesbyextension(@PathVariable("path") String extenstion) {
        String file_path = System.getProperty("user.dir") + "/uploads";
        File directory = new File(file_path);
        String[] file_names = directory.list();
        String[] extenss = new String[file_names.length];
        for (int i = 0; i < file_names.length; i++) {
            if (file_names[i].endsWith(extenstion)) {
                extenss[i] = file_names[i];
            }
        }

        return extenss;
    }

    @RequestMapping(value = "/file/id : {path:.+}", method = RequestMethod.GET)
    public ResponseEntity downloadfile(@PathVariable("path") String filename) throws FileNotFoundException {

        String folder_path = System.getProperty("user.dir") + "/uploads";
        File directory = new File(folder_path);
        String[] filenames = directory.list();
        boolean contains = Arrays.asList(filenames).contains(filename);
        if (!contains) {
            return new ResponseEntity("FIle Not Found", HttpStatus.NOT_FOUND);
        }

        String file_path = System.getProperty("user.dir") + "/uploads" +
                File.separator + filename;
        File file = new File(file_path);
        InputStreamResource resource = new InputStreamResource(new FileInputStream(file));

        HttpHeaders headers = new HttpHeaders();

        String contentType = "application/octet-stream";
        String headerValue = "attachment; filename=\"" + resource.getFilename() + "\"";

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                .header(HttpHeaders.CONTENT_DISPOSITION, headerValue)
                .body(resource);

    }

    @RequestMapping(value = "/config/storage/upload", method = RequestMethod.POST)
    public String upload_file_at_specific_path_in_server(@RequestParam("filePath") String filepath,
            @RequestParam("file") MultipartFile file) {
        System.setProperty("my.custom.folder.path", filepath);

        String file_path = System.getProperty("my.custom.folder.path") + File.separator + file.getOriginalFilename();
        String file_upload_status = null;
        try {
            FileOutputStream fout = new FileOutputStream(file_path);// in that file_path file is upload
            fout.write(file.getBytes());
            fout.close();
            file_upload_status = "file upload successfully";
        } catch (Exception e) {
            e.printStackTrace();
            file_upload_status = "unable to upload" + e;
        }
        return file_upload_status;
    }
}
