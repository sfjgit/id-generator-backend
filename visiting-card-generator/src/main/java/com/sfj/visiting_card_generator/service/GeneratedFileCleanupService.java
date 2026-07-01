package com.sfj.visiting_card_generator.service;

import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.ContextClosedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;

import java.io.File;

@Service
public class GeneratedFileCleanupService {

    private static final String GENERATED_DIR = "generated";

    @EventListener(ApplicationReadyEvent.class)
    public void cleanupOnStartup() {
        cleanGeneratedFolder();
    }

    @EventListener(ContextClosedEvent.class)
    public void cleanupOnShutdown() {
        cleanGeneratedFolder();
    }

    public void cleanGeneratedFolder() {
        File generatedFolder = new File(GENERATED_DIR);

        if (!generatedFolder.exists()) {
            return;
        }

        File[] files = generatedFolder.listFiles();

        if (files == null) {
            return;
        }

        for (File file : files) {
            deleteRecursively(file);
        }
    }

    private void deleteRecursively(File file) {
        if (file.isDirectory()) {
            File[] childFiles = file.listFiles();
            if (childFiles != null) {
                for (File child : childFiles) {
                    deleteRecursively(child);
                }
            }
        }

        if (!file.delete()) {
            System.err.println(
                    "Unable to delete generated file: "
                            + file.getAbsolutePath()
            );
        }
    }
}
