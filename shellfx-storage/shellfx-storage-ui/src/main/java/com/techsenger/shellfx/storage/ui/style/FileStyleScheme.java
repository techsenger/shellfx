/*
 * Copyright 2024-2026 Pavel Castornii.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.techsenger.shellfx.storage.ui.style;

/**
 * The styles of the kinds of files for one theme: directories, files, links of every kind, other entries and every
 * type of a regular file, plus the masks of the states (executable, unavailable, error, hidden, marked) that are laid
 * over the style of the kind. A scheme can be extended by an application that knows more kinds of files.
 *
 * @author Pavel Castornii
 */
public class FileStyleScheme {

    private FileStyleSettings directory = new FileStyleSettings();

    private FileStyleSettings directoryLink = new FileStyleSettings();

    private FileStyleSettings fileLink = new FileStyleSettings();

    private FileStyleSettings linkLink = new FileStyleSettings();

    private FileStyleSettings otherLink = new FileStyleSettings();

    private FileStyleSettings other = new FileStyleSettings();

    private FileStyleSettings file = new FileStyleSettings();

    private FileStyleSettings archiveFile = new FileStyleSettings();

    private FileStyleSettings codeFile = new FileStyleSettings();

    private FileStyleSettings textFile = new FileStyleSettings();

    private FileStyleSettings documentFile = new FileStyleSettings();

    private FileStyleSettings imageFile = new FileStyleSettings();

    private FileStyleSettings audioFile = new FileStyleSettings();

    private FileStyleSettings videoFile = new FileStyleSettings();

    private FileStyleSettings fontFile = new FileStyleSettings();

    private FileStyleSettings applicationFile = new FileStyleSettings();

    private FileStyleSettings error = new FileStyleSettings();

    private FileStyleSettings hidden = new FileStyleSettings();

    private FileStyleSettings executable = new FileStyleSettings();

    /**
     * The mask of a file of the recent storage whose own storage was not found.
     */
    private FileStyleSettings unavailable = new FileStyleSettings();

    private FileStyleSettings marked = new FileStyleSettings();

    public FileStyleSettings getDirectory() {
        return this.directory;
    }

    public void setDirectory(FileStyleSettings directory) {
        this.directory = directory;
    }

    public FileStyleSettings getDirectoryLink() {
        return this.directoryLink;
    }

    public void setDirectoryLink(FileStyleSettings directoryLink) {
        this.directoryLink = directoryLink;
    }

    public FileStyleSettings getFileLink() {
        return this.fileLink;
    }

    public void setFileLink(FileStyleSettings fileLink) {
        this.fileLink = fileLink;
    }

    public FileStyleSettings getLinkLink() {
        return this.linkLink;
    }

    public void setLinkLink(FileStyleSettings linkLink) {
        this.linkLink = linkLink;
    }

    public FileStyleSettings getOtherLink() {
        return this.otherLink;
    }

    public void setOtherLink(FileStyleSettings otherLink) {
        this.otherLink = otherLink;
    }

    public FileStyleSettings getOther() {
        return this.other;
    }

    public void setOther(FileStyleSettings other) {
        this.other = other;
    }

    public FileStyleSettings getFile() {
        return this.file;
    }

    public void setFile(FileStyleSettings file) {
        this.file = file;
    }

    public FileStyleSettings getArchiveFile() {
        return this.archiveFile;
    }

    public void setArchiveFile(FileStyleSettings archiveFile) {
        this.archiveFile = archiveFile;
    }

    public FileStyleSettings getCodeFile() {
        return this.codeFile;
    }

    public void setCodeFile(FileStyleSettings codeFile) {
        this.codeFile = codeFile;
    }

    public FileStyleSettings getTextFile() {
        return this.textFile;
    }

    public void setTextFile(FileStyleSettings textFile) {
        this.textFile = textFile;
    }

    public FileStyleSettings getDocumentFile() {
        return this.documentFile;
    }

    public void setDocumentFile(FileStyleSettings documentFile) {
        this.documentFile = documentFile;
    }

    public FileStyleSettings getImageFile() {
        return this.imageFile;
    }

    public void setImageFile(FileStyleSettings imageFile) {
        this.imageFile = imageFile;
    }

    public FileStyleSettings getAudioFile() {
        return this.audioFile;
    }

    public void setAudioFile(FileStyleSettings audioFile) {
        this.audioFile = audioFile;
    }

    public FileStyleSettings getVideoFile() {
        return this.videoFile;
    }

    public void setVideoFile(FileStyleSettings videoFile) {
        this.videoFile = videoFile;
    }

    public FileStyleSettings getFontFile() {
        return this.fontFile;
    }

    public void setFontFile(FileStyleSettings fontFile) {
        this.fontFile = fontFile;
    }

    public FileStyleSettings getApplicationFile() {
        return this.applicationFile;
    }

    public void setApplicationFile(FileStyleSettings applicationFile) {
        this.applicationFile = applicationFile;
    }

    public FileStyleSettings getError() {
        return this.error;
    }

    public void setError(FileStyleSettings error) {
        this.error = error;
    }

    public FileStyleSettings getHidden() {
        return this.hidden;
    }

    public void setHidden(FileStyleSettings hidden) {
        this.hidden = hidden;
    }

    public FileStyleSettings getExecutable() {
        return this.executable;
    }

    public void setExecutable(FileStyleSettings executable) {
        this.executable = executable;
    }

    public FileStyleSettings getUnavailable() {
        return this.unavailable;
    }

    public void setUnavailable(FileStyleSettings unavailable) {
        this.unavailable = unavailable;
    }

    public FileStyleSettings getMarked() {
        return this.marked;
    }

    public void setMarked(FileStyleSettings marked) {
        this.marked = marked;
    }
}
