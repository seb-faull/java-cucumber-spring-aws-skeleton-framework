package com.happytesting.aws.client.s3.service;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import com.happytesting.core.HappyTestingTestException;
import lombok.extern.slf4j.Slf4j;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.core.sync.ResponseTransformer;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.HeadObjectRequest;
import software.amazon.awssdk.services.s3.model.ListObjectsV2Request;
import software.amazon.awssdk.services.s3.model.ListObjectsV2Response;
import software.amazon.awssdk.services.s3.model.NoSuchKeyException;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.model.S3Exception;
import software.amazon.awssdk.services.s3.model.S3Object;

@Slf4j
public abstract class S3AbstractService {

    private final S3Client s3Client;
    private final String bucketName;

    public S3AbstractService(String bucketName, S3Client s3Client) {
        this.bucketName = bucketName;
        this.s3Client = s3Client;
    }

    public void uploadFile(String fileName, File file) {
        try {
            PutObjectRequest putObjectRequest = PutObjectRequest.builder()
                    .bucket(bucketName)
                    .key(fileName)
                    .build();

            s3Client.putObject(putObjectRequest, RequestBody.fromFile(file));
            log.info("Successfully uploaded file '{}' to bucket '{}'.", fileName, bucketName);
        } catch (Exception e) {
            log.error("Error uploading file '{}' to bucket '{}': {}", fileName, bucketName, e.getMessage());
            throw new HappyTestingTestException("Failed to upload file to S3");
        }
    }

    public File downloadFile(String fileName, String downloadDir) {
        Path downloadPath = Paths.get(downloadDir, fileName);
        File localFile = downloadPath.toFile();

        try {
            Files.createDirectories(downloadPath.getParent());
            log.info("Download directory '{}' created successfully.", downloadDir);
        } catch (IOException e) {
            log.error("Failed to create download directory '{}'.", downloadDir);
            throw new HappyTestingTestException("Error creating download directory");
        }

        GetObjectRequest getObjectRequest = GetObjectRequest.builder()
                .bucket(bucketName)
                .key(fileName)
                .build();
        try {
            s3Client.getObject(getObjectRequest, ResponseTransformer.toFile(localFile));

            return localFile;

        } catch (S3Exception e) {
            log.error("Failed to download file '{}'. AWS Error: {}", fileName, e.awsErrorDetails().errorMessage());
            throw new HappyTestingTestException("Error downloading file from S3");
        }
    }

    public void deleteFile(String fileName) {
        if (fileName == null || fileName.isEmpty()) {
            throw new IllegalArgumentException("File name cannot be null or empty.");
        }

        try {
            DeleteObjectRequest deleteObjectRequest = DeleteObjectRequest.builder()
                    .bucket(bucketName)
                    .key(fileName)
                    .build();

            s3Client.deleteObject(deleteObjectRequest);
            log.info("Successfully deleted file '{}' from bucket '{}'.", fileName, bucketName);
        } catch (S3Exception e) {
            log.error("Failed to delete file '{}' from bucket '{}'. Error: {}", fileName, bucketName, e.awsErrorDetails().errorMessage());
            throw new HappyTestingTestException("Error deleting file from S3");
        }
    }

    public boolean doesFileExist(String fileName) {
        try {
            s3Client.headObject(HeadObjectRequest.builder()
                    .bucket(bucketName)
                    .key(fileName)
                    .build());
            log.info("File '{}' exists in bucket '{}'.", fileName, bucketName);
            return true;
        } catch (NoSuchKeyException e) {
            log.warn("File '{}' does not exist in bucket '{}'.", fileName, bucketName);
            return false;
        } catch (S3Exception e) {
            log.error("Error while checking if file '{}' exists in bucket '{}'. Reason: {}", fileName, bucketName, e.awsErrorDetails().errorMessage());
            return false;
        }
    }

    public List<String> doesFileExistLastModifiedAfter(String parquetFilePath, Instant lastModifiedAfter) {
        String continuationToken = null;
        List<S3Object> matchingFiles = new ArrayList<>();

        do {
            ListObjectsV2Request.Builder requestBuilder = ListObjectsV2Request.builder()
                    .bucket(bucketName)
                    .prefix(parquetFilePath);

            if (continuationToken != null) {
                requestBuilder.continuationToken(continuationToken);
            }

            ListObjectsV2Response response = s3Client.listObjectsV2(requestBuilder.build());

            response.contents().stream()
                    .filter(object -> object.lastModified().isAfter(lastModifiedAfter))
                    .forEach(matchingFiles::add);

            continuationToken = response.isTruncated() ? response.nextContinuationToken() : null;

        } while (continuationToken != null);

        if (matchingFiles.isEmpty()) {
            log.warn("No file found under path '{}' with last modified after '{}'", parquetFilePath, lastModifiedAfter);
        } else if (matchingFiles.size() == 1) {
            log.info("Exactly one file found: {}", matchingFiles.getFirst());
        } else {
            log.warn("Multiple files found with last modified after  '{}': {}", lastModifiedAfter, matchingFiles);
        }

        return matchingFiles.stream()
                .sorted(Comparator.comparing(S3Object::lastModified).reversed())
                .map(S3Object::key)
                .toList();
    }
}
