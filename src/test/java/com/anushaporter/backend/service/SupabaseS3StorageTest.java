package com.anushaporter.backend.service;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.springframework.test.util.ReflectionTestUtils;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class SupabaseS3StorageTest {

    @Test
    void derivesSupabasePublicUrlFromS3Endpoint() {
        S3Client s3Client = Mockito.mock(S3Client.class);
        StorageService storageService = new StorageService();
        S3ImageServiceImpl service = new S3ImageServiceImpl();

        ReflectionTestUtils.setField(service, "s3Client", s3Client);
        ReflectionTestUtils.setField(service, "storageService", storageService);
        ReflectionTestUtils.setField(service, "bucketName", "porter-media");
        ReflectionTestUtils.setField(service, "regionName", "ap-south-1");
        ReflectionTestUtils.setField(service, "s3Endpoint", "https://abcdefgh.storage.supabase.co/storage/v1/s3");
        ReflectionTestUtils.setField(service, "configuredPublicBaseUrl", "");

        String url = service.uploadImageFromBytes("hello".getBytes(), "photo.png", "image/png", "profile-photo");

        assertTrue(url.startsWith("https://abcdefgh.supabase.co/storage/v1/object/public/porter-media/profile-photo/"),
                "Unexpected URL: " + url);
        assertTrue(url.endsWith(".png"));
        assertTrue(service.isOurS3Url(url));

        // Should skip re-upload if already pointing to our Supabase bucket
        String processed = service.processAndUploadImageUri(url, "profile-photo");
        assertEquals(url, processed);
        verify(s3Client, times(1)).putObject(any(PutObjectRequest.class), any(RequestBody.class));

        // Should extract exact key when deleting a Supabase public URL
        service.deleteImage(url);
        ArgumentCaptor<DeleteObjectRequest> captor = ArgumentCaptor.forClass(DeleteObjectRequest.class);
        verify(s3Client, times(1)).deleteObject(captor.capture());
        assertEquals("porter-media", captor.getValue().bucket());
        assertTrue(captor.getValue().key().startsWith("profile-photo/"));
        assertTrue(captor.getValue().key().endsWith(".png"));
    }

    @Test
    void respectsExplicitPublicBaseUrlAndAppendsBucketIfMissing() {
        S3ImageServiceImpl service = new S3ImageServiceImpl();
        ReflectionTestUtils.setField(service, "storageService", new StorageService());
        ReflectionTestUtils.setField(service, "bucketName", "porter-media");
        ReflectionTestUtils.setField(service, "regionName", "ap-south-1");
        ReflectionTestUtils.setField(service, "s3Endpoint", "https://abcdefgh.storage.supabase.co/storage/v1/s3");
        ReflectionTestUtils.setField(service, "configuredPublicBaseUrl", "https://abcdefgh.supabase.co/storage/v1/object/public");

        assertEquals(
                "https://abcdefgh.supabase.co/storage/v1/object/public/porter-media/vehicles/cab.png",
                service.getPublicUrl("vehicles/cab.png")
        );
    }

    @Test
    void storageServiceReturnsPublicSupabaseUrlsDirectlyAndSanitizesDuplicates() {
        S3Presigner presigner = Mockito.mock(S3Presigner.class);
        StorageService storageService = new StorageService();
        ReflectionTestUtils.setField(storageService, "s3Presigner", presigner);

        String duplicated = "https://api.anushaporter.comhttps://abcdefgh.supabase.co/storage/v1/object/public/porter-media/license/abc.jpeg";
        String result = storageService.getPresignedOrSanitizedUrl(duplicated);

        assertEquals("https://abcdefgh.supabase.co/storage/v1/object/public/porter-media/license/abc.jpeg", result);
        verifyNoInteractions(presigner);
    }
}
