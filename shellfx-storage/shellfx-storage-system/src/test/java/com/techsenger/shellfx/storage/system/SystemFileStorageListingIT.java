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

package com.techsenger.shellfx.storage.system;

import com.google.common.jimfs.Configuration;
import com.google.common.jimfs.Jimfs;
import com.techsenger.annotations.Nullable;
import com.techsenger.shellfx.storage.base.DefaultStorageFile;
import com.techsenger.shellfx.storage.base.FileEntryType;
import com.techsenger.shellfx.storage.base.FileStorage;
import com.techsenger.shellfx.storage.base.FileStorageType;
import com.techsenger.shellfx.storage.base.OperationType;
import com.techsenger.shellfx.storage.base.StorageFile;
import com.techsenger.shellfx.storage.base.async.LinkUtils;
import java.io.IOException;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.FileSystem;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.NotDirectoryException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.attribute.PosixFilePermissions;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Supplier;
import java.util.stream.Stream;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import org.junit.jupiter.api.Named;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledOnOs;
import org.junit.jupiter.api.condition.OS;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * Integration tests for the system file storages ({@link UnixFileStorage} for Linux and macOS,
 * {@link WindowsFileStorage}): how they describe entries - above all links, which must be reported as links, never
 * as the file or directory they point to, so that code walking a directory tree can avoid going through them - and
 * the result and the exception of every operation (see the EAFP section of {@link FileStorage}).
 * Run against a fresh in-memory Jimfs file system of each flavor for every test, the root of which is the root of
 * the storage. What Jimfs can't imitate (Windows junctions, the Windows hidden attribute) is tested separately on
 * the real file system, only on Windows. {@link java.nio.file.AccessDeniedException} is not tested: Jimfs does not
 * enforce permissions, so there is no way to make an operation fail with it.
 *
 * @author Pavel Castornii
 */
public class SystemFileStorageListingIT {

    /**
     * @param linkName the name of the link in the listed folder.
     * @param targetPath the path the link is expected to point to.
     * @param entryType the type the file at the end of the chain of links is expected to have, {@code null} for a
     *     broken link.
     */
    private record ExpectedTarget(String linkName, Path targetPath, @Nullable FileEntryType entryType) {

    }

    /**
     * Keeps every created Jimfs file system strongly reachable for the lifetime of the test JVM - a storage only
     * keeps the root URI, not the {@link FileSystem} object itself, and Jimfs registers a file system by URI only
     * as long as something still references it; without this, an unlucky GC can collect it mid-test.
     */
    private static final List<FileSystem> RETAINED_FILE_SYSTEMS = new CopyOnWriteArrayList<>();

    private static final String CONTENT = "caf\u00e9";

    /**
     * Returns one storage factory per flavor of system: Linux, macOS and Windows. The root of each storage is the
     * root of its own fresh Jimfs file system, which is empty: the working directory Jimfs creates by default is
     * moved into the root itself, so that nothing but the test's own entries is there.
     */
    static Stream<Named<Supplier<FileStorage>>> flavors() {
        return Stream.of(
                Named.of("linux", () -> createStorage(
                        Configuration.unix().toBuilder().setWorkingDirectory("/").build(), false)),
                Named.of("macos", () -> createStorage(
                        Configuration.osX().toBuilder().setWorkingDirectory("/").build(), false)),
                Named.of("windows", () -> createStorage(
                        Configuration.windows().toBuilder().setWorkingDirectory("C:\\").build(), true)));
    }

    /**
     * Returns one storage factory per Unix flavor of system, Linux and macOS, whose file system has the POSIX
     * attributes, which Jimfs does not give by default.
     */
    static Stream<Named<Supplier<FileStorage>>> posixFlavors() {
        return Stream.of(
                Named.of("linux", () -> createStorage(Configuration.unix().toBuilder()
                        .setAttributeViews("basic", "owner", "posix").setWorkingDirectory("/").build(), false)),
                Named.of("macos", () -> createStorage(Configuration.osX().toBuilder()
                        .setAttributeViews("basic", "owner", "posix").setWorkingDirectory("/").build(), false)));
    }

    private static FileStorage createStorage(Configuration configuration, boolean windows) {
        var fileSystem = Jimfs.newFileSystem(configuration);
        RETAINED_FILE_SYSTEMS.add(fileSystem);
        var rootUri = fileSystem.getRootDirectories().iterator().next().toUri();
        if (windows) {
            return new WindowsFileStorage(FileStorageType.BASE, "test", rootUri, "test",
                    DefaultStorageFile::new,
                new DefaultStorageIconProvider(FileStorageType.BASE));
        }
        return new UnixFileStorage(FileStorageType.BASE, "test", rootUri, "test",
                DefaultStorageFile::new,
                new DefaultStorageIconProvider(FileStorageType.BASE));
    }

    /**
     * Verifies that each of the expected links is listed as a link, with the expected target.
     */
    private static void assertTargets(FileStorage storage, List<StorageFile> files,
            ExpectedTarget... expectedTargets) throws IOException {
        for (var expected : expectedTargets) {
            var link = find(files, expected.linkName());
            assertThat(link.getEntryType()).as(expected.linkName()).isEqualTo(FileEntryType.LINK);
            var target = link.getLink();
            assertThat(target).as(expected.linkName()).isNotNull();
            assertThat(Paths.get(target.getTargetUri())).as(expected.linkName()).isEqualTo(expected.targetPath());
            assertThat(targetEntryType(storage, link)).as(expected.linkName()).isEqualTo(expected.entryType());
        }
    }

    /**
     * Follows the link the way the second loading phase does, and returns the type of the file at the end of its
     * chain, or {@code null} if the link is broken.
     */
    private static @Nullable FileEntryType targetEntryType(FileStorage storage, StorageFile link)
            throws IOException {
        try {
            return LinkUtils.getTarget(List.of(storage), link).getEntryType();
        } catch (NoSuchFileException ex) {
            return null;
        }
    }

    private static StorageFile find(List<StorageFile> files, String name) {
        return files.stream().filter(file -> file.getName().equals(name)).findFirst().orElseThrow();
    }

    private static Path rootOf(FileStorage storage) {
        return Paths.get(storage.getUri());
    }

    @ParameterizedTest
    @MethodSource("flavors")
    public void getFiles_regularEntries_haveTheirOwnTypeAndSizeAndNoTarget(Supplier<FileStorage> storageFactory)
            throws Exception {
        var storage = storageFactory.get();
        var root = Paths.get(storage.getUri());
        Files.writeString(root.resolve("file.txt"), "hello");
        Files.createDirectory(root.resolve("folder"));

        var files = storage.getFiles(root.toUri(), OperationType.PRIMARY);

        assertThat(files).extracting(StorageFile::getName).containsExactlyInAnyOrder("file.txt", "folder");
        var file = find(files, "file.txt");
        assertThat(file.getEntryType()).isEqualTo(FileEntryType.FILE);
        assertThat(file.getSize()).isEqualTo(5L);
        assertThat(file.isLink()).isFalse();
        assertThat(file.getLink()).isNull();
        var folder = find(files, "folder");
        assertThat(folder.getEntryType()).isEqualTo(FileEntryType.DIRECTORY);
        assertThat(folder.isLink()).isFalse();
        assertThat(folder.getLink()).isNull();
    }

    @ParameterizedTest
    @MethodSource("flavors")
    public void getFiles_symbolicLinkToFile_listedAsLinkPointingToTheFile(Supplier<FileStorage> storageFactory)
            throws Exception {
        var storage = storageFactory.get();
        var root = Paths.get(storage.getUri());
        var target = Files.writeString(root.resolve("target.txt"), "hello");
        Files.createSymbolicLink(root.resolve("link"), target);

        var files = storage.getFiles(root.toUri(), OperationType.PRIMARY);

        var link = find(files, "link");
        assertThat(link.getEntryType()).isEqualTo(FileEntryType.LINK);
        assertThat(link.isLink()).isTrue();
        assertThat(link.isFile()).isFalse();
        assertThat(link.isDirectory()).isFalse();
        assertThat(Paths.get(link.getLink().getTargetUri())).isEqualTo(target);
        assertThat(targetEntryType(storage, link)).isEqualTo(FileEntryType.FILE);
        assertThat(find(files, "target.txt").isLink()).isFalse();
    }

    @ParameterizedTest
    @MethodSource("flavors")
    public void getFiles_symbolicLinkToFolder_listedAsLinkNotAsFolder(Supplier<FileStorage> storageFactory)
            throws Exception {
        var storage = storageFactory.get();
        var root = Paths.get(storage.getUri());
        var target = Files.createDirectory(root.resolve("target"));
        Files.createSymbolicLink(root.resolve("link"), target);

        var files = storage.getFiles(root.toUri(), OperationType.PRIMARY);

        var link = find(files, "link");
        assertThat(link.getEntryType()).isEqualTo(FileEntryType.LINK);
        assertThat(link.isLink()).isTrue();
        assertThat(link.isDirectory()).isFalse();
        assertThat(Paths.get(link.getLink().getTargetUri())).isEqualTo(target);
        assertThat(targetEntryType(storage, link)).isEqualTo(FileEntryType.DIRECTORY);
    }

    @ParameterizedTest
    @MethodSource("flavors")
    public void getFiles_relativeSymbolicLink_targetResolvedAgainstTheFolderOfTheLink(
            Supplier<FileStorage> storageFactory) throws Exception {
        var storage = storageFactory.get();
        var root = Paths.get(storage.getUri());
        var real = Files.writeString(root.resolve("real.txt"), "hello");
        var subFolder = Files.createDirectory(root.resolve("sub"));
        var relativeTarget = subFolder.getFileSystem().getPath("..", "real.txt");
        Files.createSymbolicLink(subFolder.resolve("link"), relativeTarget);

        var files = storage.getFiles(subFolder.toUri(), OperationType.PRIMARY);

        var link = find(files, "link");
        assertThat(link.isLink()).isTrue();
        assertThat(Paths.get(link.getLink().getTargetUri())).isEqualTo(real);
        assertThat(targetEntryType(storage, link)).isEqualTo(FileEntryType.FILE);
    }

    @ParameterizedTest
    @MethodSource("flavors")
    public void getFiles_linkStatingDotSlashPath_targetPathIsNormalized(Supplier<FileStorage> storageFactory)
            throws Exception {
        var storage = storageFactory.get();
        var root = Paths.get(storage.getUri());
        var folder = Files.createDirectory(root.resolve("tmp"));
        Files.createSymbolicLink(root.resolve("link"), root.getFileSystem().getPath(".", "tmp"));

        var files = storage.getFiles(root.toUri(), OperationType.PRIMARY);

        assertTargets(storage, files, new ExpectedTarget("link", folder, FileEntryType.DIRECTORY));
        assertThat(find(files, "link").getLink().getTargetUri().toString()).doesNotContain("/./");
    }

    @ParameterizedTest
    @MethodSource("flavors")
    public void getFiles_brokenSymbolicLink_stillListedAsLinkWithItsTargetPath(Supplier<FileStorage> storageFactory)
            throws Exception {
        var storage = storageFactory.get();
        var root = Paths.get(storage.getUri());
        var missing = root.resolve("missing.txt");
        Files.createSymbolicLink(root.resolve("link"), missing);

        var files = storage.getFiles(root.toUri(), OperationType.PRIMARY);

        var link = find(files, "link");
        assertThat(link.getEntryType()).isEqualTo(FileEntryType.LINK);
        assertThat(link.isLink()).isTrue();
        assertThat(link.getLink()).isNotNull();
        assertThat(Paths.get(link.getLink().getTargetUri())).isEqualTo(missing);
        assertThat(targetEntryType(storage, link)).isNull();
        assertThat(Files.exists(missing)).isFalse();
    }

    @ParameterizedTest
    @MethodSource("flavors")
    public void getFiles_chainOfThreeLinksToFile_everyLinkStatesTheNextOneAndTargetsTheFile(
            Supplier<FileStorage> storageFactory) throws Exception {
        var storage = storageFactory.get();
        var root = Paths.get(storage.getUri());
        var target = Files.writeString(root.resolve("target.txt"), "hello");
        var link3 = Files.createSymbolicLink(root.resolve("link3"), target);
        var link2 = Files.createSymbolicLink(root.resolve("link2"), link3);
        Files.createSymbolicLink(root.resolve("link1"), link2);

        var files = storage.getFiles(root.toUri(), OperationType.PRIMARY);

        assertTargets(storage, files,
                new ExpectedTarget("link1", link2, FileEntryType.FILE),
                new ExpectedTarget("link2", link3, FileEntryType.FILE),
                new ExpectedTarget("link3", target, FileEntryType.FILE));
    }

    @ParameterizedTest
    @MethodSource("flavors")
    public void getFiles_chainOfThreeLinksToFolder_everyLinkStatesTheNextOneAndTargetsTheFolder(
            Supplier<FileStorage> storageFactory) throws Exception {
        var storage = storageFactory.get();
        var root = Paths.get(storage.getUri());
        var target = Files.createDirectory(root.resolve("target"));
        var link3 = Files.createSymbolicLink(root.resolve("link3"), target);
        var link2 = Files.createSymbolicLink(root.resolve("link2"), link3);
        Files.createSymbolicLink(root.resolve("link1"), link2);

        var files = storage.getFiles(root.toUri(), OperationType.PRIMARY);

        assertTargets(storage, files,
                new ExpectedTarget("link1", link2, FileEntryType.DIRECTORY),
                new ExpectedTarget("link2", link3, FileEntryType.DIRECTORY),
                new ExpectedTarget("link3", target, FileEntryType.DIRECTORY));
    }

    @ParameterizedTest
    @MethodSource("flavors")
    public void getFiles_chainOfThreeLinksEndingNowhere_everyLinkIsBroken(Supplier<FileStorage> storageFactory)
            throws Exception {
        var storage = storageFactory.get();
        var root = Paths.get(storage.getUri());
        var missing = root.resolve("missing.txt");
        var link3 = Files.createSymbolicLink(root.resolve("link3"), missing);
        var link2 = Files.createSymbolicLink(root.resolve("link2"), link3);
        Files.createSymbolicLink(root.resolve("link1"), link2);

        var files = storage.getFiles(root.toUri(), OperationType.PRIMARY);

        assertTargets(storage, files,
                new ExpectedTarget("link1", link2, null),
                new ExpectedTarget("link2", link3, null),
                new ExpectedTarget("link3", missing, null));
    }

    @ParameterizedTest
    @MethodSource("flavors")
    public void getFiles_linksFormingACycle_bothLinksAreBrokenButStateTheOther(Supplier<FileStorage> storageFactory)
            throws Exception {
        var storage = storageFactory.get();
        var root = Paths.get(storage.getUri());
        var a = root.resolve("a");
        var b = root.resolve("b");
        Files.createSymbolicLink(a, b);
        Files.createSymbolicLink(b, a);

        var files = storage.getFiles(root.toUri(), OperationType.PRIMARY);

        assertTargets(storage, files,
                new ExpectedTarget("a", b, null),
                new ExpectedTarget("b", a, null));
    }

    @ParameterizedTest
    @MethodSource("flavors")
    public void getFile_symbolicLink_returnedAsLink(Supplier<FileStorage> storageFactory) throws Exception {
        var storage = storageFactory.get();
        var root = Paths.get(storage.getUri());
        var target = Files.createDirectory(root.resolve("target"));
        var link = Files.createSymbolicLink(root.resolve("link"), target);

        var file = storage.getFile(link.toUri(), OperationType.PRIMARY);

        assertThat(file.getEntryType()).isEqualTo(FileEntryType.LINK);
        assertThat(file.isLink()).isTrue();
        assertThat(Paths.get(file.getLink().getTargetUri())).isEqualTo(target);
        assertThat(targetEntryType(storage, file)).isEqualTo(FileEntryType.DIRECTORY);
    }

    @ParameterizedTest
    @MethodSource("flavors")
    public void getDirectories_symbolicLinkToFolder_notListedAsDirectory(Supplier<FileStorage> storageFactory)
            throws Exception {
        var storage = storageFactory.get();
        var root = Paths.get(storage.getUri());
        var target = Files.createDirectory(root.resolve("target"));
        Files.createSymbolicLink(root.resolve("link"), target);

        var directories = storage.getDirectories(root.toUri(), OperationType.PRIMARY);

        assertThat(directories).extracting(StorageFile::getName).containsExactly("target");
    }

    @ParameterizedTest
    @MethodSource("flavors")
    public void getFilesRecursively_symbolicLinkToFolder_listedButNotEntered(Supplier<FileStorage> storageFactory)
            throws Exception {
        var storage = storageFactory.get();
        var root = Paths.get(storage.getUri());
        var target = Files.createDirectory(root.resolve("target"));
        Files.writeString(target.resolve("inside.txt"), "hello");
        Files.createSymbolicLink(root.resolve("link"), target);

        var files = storage.getFilesRecursively(root.toUri(), OperationType.PRIMARY);

        assertThat(files).extracting(StorageFile::getName).containsExactlyInAnyOrder("target", "inside.txt", "link");
        assertThat(find(files, "link").isLink()).isTrue();
    }

    @ParameterizedTest
    @MethodSource("flavors")
    public void getFiles_nameStartingWithDot_hiddenOnlyOnLinuxAndMacos(Supplier<FileStorage> storageFactory)
            throws Exception {
        var storage = storageFactory.get();
        var root = Paths.get(storage.getUri());
        Files.writeString(root.resolve(".dotfile"), "hello");
        Files.writeString(root.resolve("visible"), "hello");

        var files = storage.getFiles(root.toUri(), OperationType.PRIMARY);

        assertThat(find(files, ".dotfile").isHidden()).isEqualTo(!(storage instanceof WindowsFileStorage));
        assertThat(find(files, "visible").isHidden()).isFalse();
    }

    @Test
    public void refersToStorage_unixStorage_trueOnlyForFileScheme() {
        var storage = new UnixFileStorage(FileStorageType.BASE, "/", URI.create("file:///"),
                "/", DefaultStorageFile::new,
                new DefaultStorageIconProvider(FileStorageType.BASE));

        assertThat(storage.refersToStorage(URI.create("file:///home/user/a.txt"))).isTrue();
        assertThat(storage.refersToStorage(URI.create("FILE:///home/user/a.txt"))).isTrue();
        assertThat(storage.refersToStorage(URI.create("http://host/a.txt"))).isFalse();
    }

    @Test
    public void refersToStorage_windowsStorage_trueOnlyForTheSameDriveIgnoringCase() {
        var storage = new WindowsFileStorage(FileStorageType.BASE, "C:", URI.create("file:///C:/"),
                "C:", DefaultStorageFile::new,
                new DefaultStorageIconProvider(FileStorageType.BASE));

        assertThat(storage.refersToStorage(URI.create("file:///C:/dir/a.txt"))).isTrue();
        assertThat(storage.refersToStorage(URI.create("file:///c:/dir/a.txt"))).isTrue();
        assertThat(storage.refersToStorage(URI.create("file:///D:/dir/a.txt"))).isFalse();
    }

    @ParameterizedTest
    @MethodSource("flavors")
    public void properties_storageOfBaseType_reportWhatItWasCreatedWith(Supplier<FileStorage> storageFactory) {
        var storage = storageFactory.get();

        assertThat(storage.getType()).isEqualTo(FileStorageType.BASE);
        assertThat(storage.getName()).isEqualTo("test");
        assertThat(storage.getUri()).isNotNull();
        assertThat(storage.getIconProvider()).isNotNull();
    }

    @ParameterizedTest
    @MethodSource("flavors")
    public void getRoot_always_virtualDirectoryWithTheUriAndNameOfTheStorage(Supplier<FileStorage> storageFactory) {
        var storage = storageFactory.get();

        var root = storage.getRoot();

        assertThat(root.isVirtual()).isTrue();
        assertThat(root.getEntryType()).isEqualTo(FileEntryType.DIRECTORY);
        assertThat(root.getUri()).isEqualTo(storage.getUri());
        assertThat(root.getName()).isEqualTo("test");
        assertThat(root.getStorage()).isSameAs(storage);
    }

    @ParameterizedTest
    @MethodSource("flavors")
    public void createVirtual_withUri_virtualEntryOfTheGivenTypeNameAndUri(Supplier<FileStorage> storageFactory) {
        var storage = storageFactory.get();
        var uri = rootOf(storage).resolve("pending").toUri();

        var file = storage.createVirtual(uri, FileEntryType.DIRECTORY, "pending");

        assertThat(file.isVirtual()).isTrue();
        assertThat(file.getEntryType()).isEqualTo(FileEntryType.DIRECTORY);
        assertThat(file.getName()).isEqualTo("pending");
        assertThat(file.getUri()).isEqualTo(uri);
        assertThat(file.getStorage()).isSameAs(storage);
        assertThat(Files.exists(rootOf(storage).resolve("pending"))).isFalse();
    }

    @ParameterizedTest
    @MethodSource("flavors")
    public void createVirtual_withoutUri_virtualEntryWithoutUri(Supplier<FileStorage> storageFactory) {
        var storage = storageFactory.get();

        var file = storage.createVirtual(null, FileEntryType.FILE, "new.txt");

        assertThat(file.isVirtual()).isTrue();
        assertThat(file.getEntryType()).isEqualTo(FileEntryType.FILE);
        assertThat(file.getName()).isEqualTo("new.txt");
        assertThat(file.getUri()).isNull();
    }

    @ParameterizedTest
    @MethodSource("flavors")
    public void getDirectories_foldersAndFiles_onlyFoldersListed(Supplier<FileStorage> storageFactory)
            throws Exception {
        var storage = storageFactory.get();
        var root = rootOf(storage);
        Files.createDirectory(root.resolve("a"));
        Files.createDirectory(root.resolve("b"));
        Files.writeString(root.resolve("file.txt"), CONTENT);

        var directories = storage.getDirectories(root.toUri(), OperationType.PRIMARY);

        assertThat(directories).extracting(StorageFile::getName).containsExactlyInAnyOrder("a", "b");
        assertThat(directories).allMatch(StorageFile::isDirectory);
    }

    @ParameterizedTest
    @MethodSource("flavors")
    public void getDirectories_emptyFolder_emptyList(Supplier<FileStorage> storageFactory) throws Exception {
        var storage = storageFactory.get();

        assertThat(storage.getDirectories(rootOf(storage).toUri(), OperationType.PRIMARY)).isEmpty();
    }

    @ParameterizedTest
    @MethodSource("flavors")
    public void getDirectories_missingFolder_noSuchFileException(Supplier<FileStorage> storageFactory) {
        var storage = storageFactory.get();
        var missing = rootOf(storage).resolve("missing").toUri();

        assertThatThrownBy(() -> storage.getDirectories(missing, OperationType.PRIMARY))
                .isInstanceOf(NoSuchFileException.class);
    }

    @ParameterizedTest
    @MethodSource("flavors")
    public void getDirectories_regularFile_notDirectoryException(Supplier<FileStorage> storageFactory)
            throws Exception {
        var storage = storageFactory.get();
        var file = Files.writeString(rootOf(storage).resolve("file.txt"), CONTENT);

        assertThatThrownBy(() -> storage.getDirectories(file.toUri(), OperationType.PRIMARY))
                .isInstanceOf(NotDirectoryException.class);
    }

    @ParameterizedTest
    @MethodSource("flavors")
    public void getFiles_foldersAndFiles_everyDirectChildListedButNotTheDeeperOnes(Supplier<FileStorage> storageFactory)
            throws Exception {
        var storage = storageFactory.get();
        var root = rootOf(storage);
        var folder = Files.createDirectory(root.resolve("folder"));
        Files.writeString(folder.resolve("deep.txt"), CONTENT);
        Files.writeString(root.resolve("file.txt"), CONTENT);

        var files = storage.getFiles(root.toUri(), OperationType.PRIMARY);

        assertThat(files).extracting(StorageFile::getName).containsExactlyInAnyOrder("folder", "file.txt");
    }

    @ParameterizedTest
    @MethodSource("flavors")
    public void getFiles_emptyFolder_emptyList(Supplier<FileStorage> storageFactory) throws Exception {
        var storage = storageFactory.get();

        assertThat(storage.getFiles(rootOf(storage).toUri(), OperationType.PRIMARY)).isEmpty();
    }

    @ParameterizedTest
    @MethodSource("flavors")
    public void getFiles_missingFolder_noSuchFileException(Supplier<FileStorage> storageFactory) {
        var storage = storageFactory.get();
        var missing = rootOf(storage).resolve("missing").toUri();

        assertThatThrownBy(() -> storage.getFiles(missing, OperationType.PRIMARY))
                .isInstanceOf(NoSuchFileException.class);
    }

    @ParameterizedTest
    @MethodSource("flavors")
    public void getFiles_regularFile_notDirectoryException(Supplier<FileStorage> storageFactory) throws Exception {
        var storage = storageFactory.get();
        var file = Files.writeString(rootOf(storage).resolve("file.txt"), CONTENT);

        assertThatThrownBy(() -> storage.getFiles(file.toUri(), OperationType.PRIMARY))
                .isInstanceOf(NotDirectoryException.class);
    }

    @ParameterizedTest
    @MethodSource("flavors")
    public void getFilesRecursively_nestedTree_allDescendantsWithFolderBeforeItsContent(
            Supplier<FileStorage> storageFactory) throws Exception {
        var storage = storageFactory.get();
        var root = rootOf(storage);
        var outer = Files.createDirectory(root.resolve("outer"));
        var inner = Files.createDirectory(outer.resolve("inner"));
        Files.writeString(inner.resolve("deep.txt"), CONTENT);
        Files.writeString(outer.resolve("middle.txt"), CONTENT);
        Files.writeString(root.resolve("top.txt"), CONTENT);

        var files = storage.getFilesRecursively(root.toUri(), OperationType.PRIMARY);

        var names = files.stream().map(StorageFile::getName).toList();
        assertThat(names).containsExactlyInAnyOrder("outer", "inner", "deep.txt", "middle.txt", "top.txt");
        assertThat(names.indexOf("outer")).isLessThan(names.indexOf("inner"));
        assertThat(names.indexOf("inner")).isLessThan(names.indexOf("deep.txt"));
        assertThat(names.indexOf("outer")).isLessThan(names.indexOf("middle.txt"));
    }

    @ParameterizedTest
    @MethodSource("flavors")
    public void getFilesRecursively_subFolder_theFolderItselfNotIncluded(Supplier<FileStorage> storageFactory)
            throws Exception {
        var storage = storageFactory.get();
        var folder = Files.createDirectory(rootOf(storage).resolve("folder"));
        Files.writeString(folder.resolve("inside.txt"), CONTENT);

        var files = storage.getFilesRecursively(folder.toUri(), OperationType.PRIMARY);

        assertThat(files).extracting(StorageFile::getName).containsExactly("inside.txt");
    }

    @ParameterizedTest
    @MethodSource("flavors")
    public void getFilesRecursively_emptyFolder_emptyList(Supplier<FileStorage> storageFactory) throws Exception {
        var storage = storageFactory.get();

        assertThat(storage.getFilesRecursively(rootOf(storage).toUri(), OperationType.PRIMARY)).isEmpty();
    }

    @ParameterizedTest
    @MethodSource("flavors")
    public void getFilesRecursively_missingFolder_noSuchFileException(Supplier<FileStorage> storageFactory) {
        var storage = storageFactory.get();
        var missing = rootOf(storage).resolve("missing").toUri();

        assertThatThrownBy(() -> storage.getFilesRecursively(missing, OperationType.PRIMARY))
                .isInstanceOf(NoSuchFileException.class);
    }

    @ParameterizedTest
    @MethodSource("flavors")
    public void getFile_regularFile_describedWithNameTypeAndSize(Supplier<FileStorage> storageFactory)
            throws Exception {
        var storage = storageFactory.get();
        var path = Files.write(rootOf(storage).resolve("file.txt"), new byte[] {1, 2, 3});

        var file = storage.getFile(path.toUri(), OperationType.PRIMARY);

        assertThat(file.getName()).isEqualTo("file.txt");
        assertThat(file.getEntryType()).isEqualTo(FileEntryType.FILE);
        assertThat(file.getSize()).isEqualTo(3L);
        assertThat(file.isVirtual()).isFalse();
        assertThat(file.getStorage()).isSameAs(storage);
    }

    @ParameterizedTest
    @MethodSource("flavors")
    public void getFile_folder_describedAsDirectory(Supplier<FileStorage> storageFactory) throws Exception {
        var storage = storageFactory.get();
        var path = Files.createDirectory(rootOf(storage).resolve("folder"));

        var file = storage.getFile(path.toUri(), OperationType.PRIMARY);

        assertThat(file.getName()).isEqualTo("folder");
        assertThat(file.getEntryType()).isEqualTo(FileEntryType.DIRECTORY);
        assertThat(file.isVirtual()).isFalse();
    }

    @ParameterizedTest
    @MethodSource("flavors")
    public void getFile_rootUri_theRootDirectory(Supplier<FileStorage> storageFactory) throws Exception {
        var storage = storageFactory.get();

        var file = storage.getFile(storage.getUri(), OperationType.PRIMARY);

        assertThat(file.isVirtual()).isTrue();
        assertThat(file.getUri()).isEqualTo(storage.getUri());
    }

    @ParameterizedTest
    @MethodSource("flavors")
    public void getFile_missingFile_noSuchFileException(Supplier<FileStorage> storageFactory) {
        var storage = storageFactory.get();
        var missing = rootOf(storage).resolve("missing.txt").toUri();

        assertThatThrownBy(() -> storage.getFile(missing, OperationType.PRIMARY))
                .isInstanceOf(NoSuchFileException.class);
    }

    @ParameterizedTest
    @MethodSource("flavors")
    public void getParent_rootUri_null(Supplier<FileStorage> storageFactory) throws Exception {
        var storage = storageFactory.get();

        assertThat(storage.getParent(storage.getUri(), OperationType.PRIMARY)).isNull();
    }

    @ParameterizedTest
    @MethodSource("flavors")
    public void getParent_entryInRoot_theRootDirectory(Supplier<FileStorage> storageFactory) throws Exception {
        var storage = storageFactory.get();
        var path = Files.writeString(rootOf(storage).resolve("file.txt"), CONTENT);

        var parent = storage.getParent(path.toUri(), OperationType.PRIMARY);

        assertThat(parent).isNotNull();
        assertThat(parent.isVirtual()).isTrue();
        assertThat(parent.getUri()).isEqualTo(storage.getUri());
    }

    @ParameterizedTest
    @MethodSource("flavors")
    public void getParent_nestedEntry_theEnclosingFolder(Supplier<FileStorage> storageFactory) throws Exception {
        var storage = storageFactory.get();
        var folder = Files.createDirectory(rootOf(storage).resolve("folder"));
        var path = Files.writeString(folder.resolve("file.txt"), CONTENT);

        var parent = storage.getParent(path.toUri(), OperationType.PRIMARY);

        assertThat(parent).isNotNull();
        assertThat(parent.getName()).isEqualTo("folder");
        assertThat(parent.getEntryType()).isEqualTo(FileEntryType.DIRECTORY);
        assertThat(parent.isVirtual()).isFalse();
    }

    @ParameterizedTest
    @MethodSource("flavors")
    public void getParent_file_sameAsParentOfItsUri(Supplier<FileStorage> storageFactory) throws Exception {
        var storage = storageFactory.get();
        var folder = Files.createDirectory(rootOf(storage).resolve("folder"));
        var path = Files.writeString(folder.resolve("file.txt"), CONTENT);
        var file = storage.getFile(path.toUri(), OperationType.PRIMARY);

        var parent = storage.getParent(file, OperationType.PRIMARY);

        assertThat(parent).isNotNull();
        assertThat(parent.getName()).isEqualTo("folder");
    }

    @ParameterizedTest
    @MethodSource("flavors")
    public void getParent_missingParentFolder_noSuchFileException(Supplier<FileStorage> storageFactory) {
        var storage = storageFactory.get();
        var orphan = rootOf(storage).resolve("missing").resolve("file.txt").toUri();

        assertThatThrownBy(() -> storage.getParent(orphan, OperationType.PRIMARY))
                .isInstanceOf(NoSuchFileException.class);
    }

    @ParameterizedTest
    @MethodSource("flavors")
    public void getHierarchy_rootUri_onlyVirtualRoot(Supplier<FileStorage> storageFactory) throws Exception {
        var storage = storageFactory.get();

        var hierarchy = storage.getHierarchy(storage.getUri(), OperationType.PRIMARY);

        assertThat(hierarchy).hasSize(1);
        assertThat(hierarchy.get(0).isVirtual()).isTrue();
        assertThat(hierarchy.get(0).isRoot()).isTrue();
    }

    @ParameterizedTest
    @MethodSource("flavors")
    public void getHierarchy_nestedFile_chainFromRootToTheFile(Supplier<FileStorage> storageFactory) throws Exception {
        var storage = storageFactory.get();
        var first = Files.createDirectory(rootOf(storage).resolve("first"));
        var second = Files.createDirectory(first.resolve("second"));
        var path = Files.writeString(second.resolve("file.txt"), CONTENT);

        var hierarchy = storage.getHierarchy(path.toUri(), OperationType.PRIMARY);

        assertThat(hierarchy).extracting(StorageFile::getName)
                .containsExactly(storage.getName(), "first", "second", "file.txt");
        assertThat(hierarchy).extracting(StorageFile::getEntryType).containsExactly(FileEntryType.DIRECTORY,
                FileEntryType.DIRECTORY, FileEntryType.DIRECTORY, FileEntryType.FILE);
        assertThat(hierarchy.get(0).getUri()).isEqualTo(storage.getUri());
        assertThat(hierarchy.get(0).isVirtual()).isTrue();
        assertThat(hierarchy.get(3).getUri()).isEqualTo(path.toUri());
        assertThat(hierarchy.subList(1, 4)).allMatch(f -> !f.isVirtual());
    }

    @ParameterizedTest
    @MethodSource("flavors")
    public void getHierarchy_directory_chainEndsWithTheDirectory(Supplier<FileStorage> storageFactory)
            throws Exception {
        var storage = storageFactory.get();
        var first = Files.createDirectory(rootOf(storage).resolve("first"));
        var second = Files.createDirectory(first.resolve("second"));

        var hierarchy = storage.getHierarchy(second.toUri(), OperationType.PRIMARY);

        assertThat(hierarchy).extracting(StorageFile::getName)
                .containsExactly(storage.getName(), "first", "second");
        assertThat(hierarchy.get(2).getUri()).isEqualTo(second.toUri());
    }

    @ParameterizedTest
    @MethodSource("flavors")
    public void getHierarchy_missingEntry_noSuchFileException(Supplier<FileStorage> storageFactory) {
        var storage = storageFactory.get();
        var missing = rootOf(storage).resolve("missing").resolve("file.txt").toUri();

        assertThatThrownBy(() -> storage.getHierarchy(missing, OperationType.PRIMARY))
                .isInstanceOf(NoSuchFileException.class);
    }

    @ParameterizedTest
    @MethodSource("flavors")
    public void createDirectory_freeName_folderCreated(Supplier<FileStorage> storageFactory) throws Exception {
        var storage = storageFactory.get();
        var path = rootOf(storage).resolve("folder");

        storage.createDirectory(path.toUri(), OperationType.PRIMARY);

        assertThat(Files.isDirectory(path)).isTrue();
    }

    @ParameterizedTest
    @MethodSource("flavors")
    public void createDirectory_missingParent_noSuchFileExceptionAndNothingCreated(
            Supplier<FileStorage> storageFactory) {
        var storage = storageFactory.get();
        var parent = rootOf(storage).resolve("missing");
        var path = parent.resolve("folder");

        assertThatThrownBy(() -> storage.createDirectory(path.toUri(), OperationType.PRIMARY))
                .isInstanceOf(NoSuchFileException.class);
        assertThat(Files.exists(parent)).isFalse();
    }

    @ParameterizedTest
    @MethodSource("flavors")
    public void createDirectory_existingFolder_fileAlreadyExistsException(Supplier<FileStorage> storageFactory)
            throws Exception {
        var storage = storageFactory.get();
        var path = Files.createDirectory(rootOf(storage).resolve("folder"));

        assertThatThrownBy(() -> storage.createDirectory(path.toUri(), OperationType.PRIMARY))
                .isInstanceOf(FileAlreadyExistsException.class);
    }

    @ParameterizedTest
    @MethodSource("flavors")
    public void createDirectory_existingFile_fileAlreadyExistsException(Supplier<FileStorage> storageFactory)
            throws Exception {
        var storage = storageFactory.get();
        var path = Files.writeString(rootOf(storage).resolve("entry"), CONTENT);

        assertThatThrownBy(() -> storage.createDirectory(path.toUri(), OperationType.PRIMARY))
                .isInstanceOf(FileAlreadyExistsException.class);
        assertThat(Files.isRegularFile(path)).isTrue();
    }

    @ParameterizedTest
    @MethodSource("flavors")
    public void createFile_freeName_emptyFileCreatedAndReturned(Supplier<FileStorage> storageFactory) throws Exception {
        var storage = storageFactory.get();
        var path = rootOf(storage).resolve("new.txt");

        var file = storage.createFile(path.toUri(), "new.txt", OperationType.PRIMARY);

        assertThat(Files.isRegularFile(path)).isTrue();
        assertThat(Files.size(path)).isZero();
        assertThat(file.getName()).isEqualTo("new.txt");
        assertThat(file.getEntryType()).isEqualTo(FileEntryType.FILE);
        assertThat(file.isVirtual()).isFalse();
    }

    @ParameterizedTest
    @MethodSource("flavors")
    public void createFile_missingParent_noSuchFileExceptionAndNothingCreated(Supplier<FileStorage> storageFactory) {
        var storage = storageFactory.get();
        var parent = rootOf(storage).resolve("missing");
        var path = parent.resolve("new.txt");

        assertThatThrownBy(() -> storage.createFile(path.toUri(), "new.txt", OperationType.PRIMARY))
                .isInstanceOf(NoSuchFileException.class);
        assertThat(Files.exists(parent)).isFalse();
    }

    @ParameterizedTest
    @MethodSource("flavors")
    public void createFile_existingFile_fileAlreadyExistsExceptionAndContentKept(Supplier<FileStorage> storageFactory)
            throws Exception {
        var storage = storageFactory.get();
        var path = Files.writeString(rootOf(storage).resolve("file.txt"), CONTENT);

        assertThatThrownBy(() -> storage.createFile(path.toUri(), "file.txt", OperationType.PRIMARY))
                .isInstanceOf(FileAlreadyExistsException.class);
        assertThat(Files.readString(path)).isEqualTo(CONTENT);
    }

    @ParameterizedTest
    @MethodSource("flavors")
    public void createFile_existingFolder_fileAlreadyExistsException(Supplier<FileStorage> storageFactory)
            throws Exception {
        var storage = storageFactory.get();
        var path = Files.createDirectory(rootOf(storage).resolve("entry"));

        assertThatThrownBy(() -> storage.createFile(path.toUri(), "entry", OperationType.PRIMARY))
                .isInstanceOf(FileAlreadyExistsException.class);
        assertThat(Files.isDirectory(path)).isTrue();
    }

    @ParameterizedTest
    @MethodSource("flavors")
    public void renameFile_regularFile_renamedInTheSameFolder(Supplier<FileStorage> storageFactory) throws Exception {
        var storage = storageFactory.get();
        var folder = Files.createDirectory(rootOf(storage).resolve("folder"));
        var path = Files.writeString(folder.resolve("old.txt"), CONTENT);

        storage.renameFile(path.toUri(), "new.txt", OperationType.PRIMARY);

        assertThat(Files.exists(path)).isFalse();
        assertThat(Files.readString(folder.resolve("new.txt"))).isEqualTo(CONTENT);
    }

    @ParameterizedTest
    @MethodSource("flavors")
    public void renameFile_folder_renamedTogetherWithItsContent(Supplier<FileStorage> storageFactory) throws Exception {
        var storage = storageFactory.get();
        var root = rootOf(storage);
        var folder = Files.createDirectory(root.resolve("old"));
        Files.writeString(folder.resolve("inside.txt"), CONTENT);

        storage.renameFile(folder.toUri(), "new", OperationType.PRIMARY);

        assertThat(Files.exists(folder)).isFalse();
        assertThat(Files.readString(root.resolve("new").resolve("inside.txt"))).isEqualTo(CONTENT);
    }

    @ParameterizedTest
    @MethodSource("flavors")
    public void renameFile_missingEntry_noSuchFileException(Supplier<FileStorage> storageFactory) {
        var storage = storageFactory.get();
        var missing = rootOf(storage).resolve("missing.txt");

        assertThatThrownBy(() -> storage.renameFile(missing.toUri(), "new.txt", OperationType.PRIMARY))
                .isInstanceOf(NoSuchFileException.class);
        assertThat(Files.exists(rootOf(storage).resolve("new.txt"))).isFalse();
    }

    @ParameterizedTest
    @MethodSource("flavors")
    public void renameFile_nameTakenByAnotherEntry_fileAlreadyExistsExceptionAndBothKept(
            Supplier<FileStorage> storageFactory) throws Exception {
        var storage = storageFactory.get();
        var root = rootOf(storage);
        var source = Files.writeString(root.resolve("source.txt"), "source");
        var taken = Files.writeString(root.resolve("taken.txt"), "taken");

        assertThatThrownBy(() -> storage.renameFile(source.toUri(), "taken.txt", OperationType.PRIMARY))
                .isInstanceOf(FileAlreadyExistsException.class);
        assertThat(Files.readString(source)).isEqualTo("source");
        assertThat(Files.readString(taken)).isEqualTo("taken");
    }

    @ParameterizedTest
    @MethodSource("flavors")
    public void writeFileBytes_missingFile_fileCreatedWithTheContent(Supplier<FileStorage> storageFactory)
            throws Exception {
        var storage = storageFactory.get();
        var path = rootOf(storage).resolve("data.bin");

        storage.writeFile(path.toUri(), new byte[] {1, 2, 3}, OperationType.PRIMARY);

        assertThat(Files.readAllBytes(path)).containsExactly(1, 2, 3);
    }

    @ParameterizedTest
    @MethodSource("flavors")
    public void writeFileBytes_existingFile_oldContentReplaced(Supplier<FileStorage> storageFactory) throws Exception {
        var storage = storageFactory.get();
        var path = Files.write(rootOf(storage).resolve("data.bin"), new byte[] {9, 9, 9, 9, 9});

        storage.writeFile(path.toUri(), new byte[] {1, 2}, OperationType.PRIMARY);

        assertThat(Files.readAllBytes(path)).containsExactly(1, 2);
    }

    @ParameterizedTest
    @MethodSource("flavors")
    public void writeFileBytes_missingParent_noSuchFileException(Supplier<FileStorage> storageFactory) {
        var storage = storageFactory.get();
        var path = rootOf(storage).resolve("missing").resolve("data.bin");

        assertThatThrownBy(() -> storage.writeFile(path.toUri(), new byte[] {1}, OperationType.PRIMARY))
                .isInstanceOf(NoSuchFileException.class);
    }

    @ParameterizedTest
    @MethodSource("flavors")
    public void writeFileBytes_folder_ioExceptionAndFolderKept(Supplier<FileStorage> storageFactory) throws Exception {
        var storage = storageFactory.get();
        var folder = Files.createDirectory(rootOf(storage).resolve("folder"));

        assertThatThrownBy(() -> storage.writeFile(folder.toUri(), new byte[] {1}, OperationType.PRIMARY))
                .isInstanceOf(IOException.class);
        assertThat(Files.isDirectory(folder)).isTrue();
    }

    @ParameterizedTest
    @MethodSource("flavors")
    public void writeFileText_missingFile_fileCreatedWithTheContent(Supplier<FileStorage> storageFactory)
            throws Exception {
        var storage = storageFactory.get();
        var path = rootOf(storage).resolve("text.txt");

        storage.writeFile(path.toUri(), CONTENT, StandardCharsets.UTF_8, OperationType.PRIMARY);

        assertThat(Files.readString(path, StandardCharsets.UTF_8)).isEqualTo(CONTENT);
    }

    @ParameterizedTest
    @MethodSource("flavors")
    public void writeFileText_existingFile_oldContentReplacedAndCharsetUsed(Supplier<FileStorage> storageFactory)
            throws Exception {
        var storage = storageFactory.get();
        var path = Files.writeString(rootOf(storage).resolve("text.txt"), "a much longer old content");

        storage.writeFile(path.toUri(), CONTENT, StandardCharsets.ISO_8859_1, OperationType.PRIMARY);

        assertThat(Files.readAllBytes(path)).containsExactly(0x63, 0x61, 0x66, 0xE9);
    }

    @ParameterizedTest
    @MethodSource("flavors")
    public void writeFileText_missingParent_noSuchFileException(Supplier<FileStorage> storageFactory) {
        var storage = storageFactory.get();
        var path = rootOf(storage).resolve("missing").resolve("text.txt");

        assertThatThrownBy(() ->
                storage.writeFile(path.toUri(), CONTENT, StandardCharsets.UTF_8, OperationType.PRIMARY))
                .isInstanceOf(NoSuchFileException.class);
    }

    @ParameterizedTest
    @MethodSource("flavors")
    public void writeFileText_folder_ioExceptionAndFolderKept(Supplier<FileStorage> storageFactory) throws Exception {
        var storage = storageFactory.get();
        var folder = Files.createDirectory(rootOf(storage).resolve("folder"));

        assertThatThrownBy(() ->
                storage.writeFile(folder.toUri(), CONTENT, StandardCharsets.UTF_8, OperationType.PRIMARY))
                .isInstanceOf(IOException.class);
        assertThat(Files.isDirectory(folder)).isTrue();
    }

    @ParameterizedTest
    @MethodSource("flavors")
    public void readFileBytes_existingFile_wholeContent(Supplier<FileStorage> storageFactory) throws Exception {
        var storage = storageFactory.get();
        var path = Files.write(rootOf(storage).resolve("data.bin"), new byte[] {1, 2, 3});

        assertThat(storage.readFile(path.toUri(), OperationType.PRIMARY)).containsExactly(1, 2, 3);
    }

    @ParameterizedTest
    @MethodSource("flavors")
    public void readFileBytes_emptyFile_emptyArray(Supplier<FileStorage> storageFactory) throws Exception {
        var storage = storageFactory.get();
        var path = Files.createFile(rootOf(storage).resolve("empty.bin"));

        assertThat(storage.readFile(path.toUri(), OperationType.PRIMARY)).isEmpty();
    }

    @ParameterizedTest
    @MethodSource("flavors")
    public void readFileBytes_missingFile_noSuchFileException(Supplier<FileStorage> storageFactory) {
        var storage = storageFactory.get();
        var missing = rootOf(storage).resolve("missing.bin").toUri();

        assertThatThrownBy(() -> storage.readFile(missing, OperationType.PRIMARY))
                .isInstanceOf(NoSuchFileException.class);
    }

    @ParameterizedTest
    @MethodSource("flavors")
    public void readFileBytes_folder_ioException(Supplier<FileStorage> storageFactory) throws Exception {
        var storage = storageFactory.get();
        var folder = Files.createDirectory(rootOf(storage).resolve("folder"));

        assertThatThrownBy(() -> storage.readFile(folder.toUri(), OperationType.PRIMARY))
                .isInstanceOf(IOException.class);
    }

    @ParameterizedTest
    @MethodSource("flavors")
    public void readFileText_existingFile_contentDecodedWithTheCharset(Supplier<FileStorage> storageFactory)
            throws Exception {
        var storage = storageFactory.get();
        var path = Files.writeString(rootOf(storage).resolve("text.txt"), CONTENT, StandardCharsets.ISO_8859_1);

        assertThat(storage.readFile(path.toUri(), StandardCharsets.ISO_8859_1, OperationType.PRIMARY))
                .isEqualTo(CONTENT);
    }

    @ParameterizedTest
    @MethodSource("flavors")
    public void readFileText_missingFile_noSuchFileException(Supplier<FileStorage> storageFactory) {
        var storage = storageFactory.get();
        var missing = rootOf(storage).resolve("missing.txt").toUri();

        assertThatThrownBy(() -> storage.readFile(missing, StandardCharsets.UTF_8, OperationType.PRIMARY))
                .isInstanceOf(NoSuchFileException.class);
    }

    @ParameterizedTest
    @MethodSource("flavors")
    public void readFileText_folder_ioException(Supplier<FileStorage> storageFactory) throws Exception {
        var storage = storageFactory.get();
        var folder = Files.createDirectory(rootOf(storage).resolve("folder"));

        assertThatThrownBy(() -> storage.readFile(folder.toUri(), StandardCharsets.UTF_8, OperationType.PRIMARY))
                .isInstanceOf(IOException.class);
    }

    @Test
    @EnabledOnOs(OS.WINDOWS)
    public void getFiles_fileWithHiddenAttribute_hiddenOnWindows(@TempDir Path directory) throws Exception {
        var hidden = Files.writeString(directory.resolve("hidden.txt"), "hello");
        Files.setAttribute(hidden, "dos:hidden", true);
        Files.writeString(directory.resolve("visible.txt"), "hello");
        var storage = new WindowsFileStorage(FileStorageType.BASE, "test", directory.toUri(),
                "test", DefaultStorageFile::new,
                new DefaultStorageIconProvider(FileStorageType.BASE));

        var files = storage.getFiles(directory.toUri(), OperationType.PRIMARY);

        assertThat(find(files, "hidden.txt").isHidden()).isTrue();
        assertThat(find(files, "visible.txt").isHidden()).isFalse();
    }

    @ParameterizedTest
    @MethodSource("posixFlavors")
    public void getFiles_unixPermissions_onlyRegularFileWithExecuteBitIsExecutable(Supplier<FileStorage> storageFactory)
            throws Exception {
        var storage = storageFactory.get();
        var root = rootOf(storage);
        var script = Files.createFile(root.resolve("run.sh"));
        Files.setPosixFilePermissions(script, PosixFilePermissions.fromString("rwxr-xr-x"));
        var data = Files.createFile(root.resolve("data.txt"));
        Files.setPosixFilePermissions(data, PosixFilePermissions.fromString("rw-r--r--"));
        var folder = Files.createDirectory(root.resolve("bin"));
        Files.setPosixFilePermissions(folder, PosixFilePermissions.fromString("rwxr-xr-x"));

        var files = storage.getFiles(root.toUri(), OperationType.SECONDARY);

        assertThat(find(files, "run.sh").isExecutable()).isTrue();
        assertThat(find(files, "data.txt").isExecutable()).isFalse();
        assertThat(find(files, "bin").isExecutable()).isFalse();
    }

    @Test
    public void getFiles_windowsExtensions_onlyRegularFileWithExecutableExtensionIsExecutable() throws Exception {
        var storage = createStorage(
                Configuration.windows().toBuilder().setWorkingDirectory("C:\\").build(), true);
        var root = rootOf(storage);
        Files.createFile(root.resolve("setup.exe"));
        Files.createFile(root.resolve("notes.txt"));
        Files.createDirectory(root.resolve("tools.exe"));

        var files = storage.getFiles(root.toUri(), OperationType.SECONDARY);

        assertThat(find(files, "setup.exe").isExecutable()).isTrue();
        assertThat(find(files, "notes.txt").isExecutable()).isFalse();
        assertThat(find(files, "tools.exe").isExecutable()).isFalse();
    }

    @ParameterizedTest
    @MethodSource("flavors")
    public void getFiles_newFile_notMarkedAndNotParentEntryAndTypeNotResolved(Supplier<FileStorage> storageFactory)
            throws Exception {
        var storage = storageFactory.get();
        var root = rootOf(storage);
        Files.writeString(root.resolve("file.txt"), "hello");

        var file = find(storage.getFiles(root.toUri(), OperationType.SECONDARY), "file.txt");

        assertThat(file.isMarked()).isFalse();
        assertThat(file.isParentEntry()).isFalse();
        assertThat(file.getType()).isNull();
        assertThat(file.getMimeType()).isNull();
    }

    @Test
    @EnabledOnOs(OS.WINDOWS)
    public void getFiles_junction_listedAsLinkAndNeverEntered(@TempDir Path tempDirectory) throws Exception {
        // the real path, as the target of the junction is found by its real path, which has no short 8.3 names
        var directory = tempDirectory.toRealPath();
        var target = Files.createDirectory(directory.resolve("target"));
        Files.writeString(target.resolve("inside.txt"), "hello");
        var junction = directory.resolve("junction");
        var process = new ProcessBuilder("cmd", "/c", "mklink", "/J", junction.toString(), target.toString())
                .inheritIO().start();
        assertThat(process.waitFor()).as("mklink /J").isZero();
        var storage = new WindowsFileStorage(FileStorageType.BASE, "test", directory.toUri(),
                "test", DefaultStorageFile::new,
                new DefaultStorageIconProvider(FileStorageType.BASE));

        var files = storage.getFiles(directory.toUri(), OperationType.PRIMARY);
        var directories = storage.getDirectories(directory.toUri(), OperationType.PRIMARY);
        var recursively = storage.getFilesRecursively(directory.toUri(), OperationType.PRIMARY);

        var link = find(files, "junction");
        assertThat(link.getEntryType()).isEqualTo(FileEntryType.LINK);
        assertThat(link.isLink()).isTrue();
        assertThat(link.isDirectory()).isFalse();
        assertThat(Paths.get(link.getLink().getTargetUri()).toRealPath()).isEqualTo(target.toRealPath());
        assertThat(targetEntryType(storage, link)).isEqualTo(FileEntryType.DIRECTORY);
        assertThat(directories).extracting(StorageFile::getName).containsExactly("target");
        assertThat(recursively).extracting(StorageFile::getName)
                .containsExactlyInAnyOrder("target", "inside.txt", "junction");
    }
}
