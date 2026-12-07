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

package com.techsenger.shellfx.storage.bookmark;

import com.techsenger.toolkit.core.xml.IndentingXmlStreamWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.List;
import javax.xml.stream.XMLOutputFactory;
import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamWriter;

/**
 *
 * @author Pavel Castornii
 */
final class BookmarksWriter {

    /**
     * Writes a known time as an ISO-8601 instant; an unknown one is left out.
     */
    private static void writeTime(XMLStreamWriter xml, long modified) throws XMLStreamException {
        if (modified != 0) {
            xml.writeAttribute("modified", Instant.ofEpochMilli(modified).toString());
        }
    }

    void write(List<BookmarkGroup> groups, Path path) throws Exception {
        XMLStreamWriter rawStreamWriter = XMLOutputFactory.newInstance()
                .createXMLStreamWriter(Files.newOutputStream(path), "UTF-8");

        try (var xml = new IndentingXmlStreamWriter(rawStreamWriter)) {
            xml.writeStartDocument("UTF-8", "1.0");
            xml.writeStartElement("Bookmarks");
            for (var group : groups) {
                xml.writeStartElement("Group");
                xml.writeAttribute("name", group.getName());
                writeTime(xml, group.getModified());
                for (var bookmark : group.getBookmarks()) {
                    xml.writeEmptyElement("Bookmark");
                    xml.writeAttribute("name", bookmark.name());
                    xml.writeAttribute("uri", bookmark.uri());
                    writeTime(xml, bookmark.modified());
                }
                xml.writeEndElement();
            }
            xml.writeEndElement();
            xml.writeEndDocument();
            xml.flush();
        }
    }
}
