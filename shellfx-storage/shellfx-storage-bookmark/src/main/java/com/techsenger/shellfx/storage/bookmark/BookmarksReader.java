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

import com.techsenger.annotations.Nullable;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import javax.xml.stream.XMLInputFactory;
import javax.xml.stream.XMLStreamConstants;
import javax.xml.stream.XMLStreamReader;

/**
 *
 * @author Pavel Castornii
 */
final class BookmarksReader {

    /**
     * Reads a time written as an ISO-8601 instant; an absent or malformed one is unknown.
     *
     * @return milliseconds since the Unix epoch, or {@code 0} if unknown
     */
    private static long readTime(XMLStreamReader xml) {
        var text = xml.getAttributeValue(null, "modified");
        if (text == null) {
            return 0;
        }
        try {
            return Instant.parse(text).toEpochMilli();
        } catch (DateTimeParseException ex) {
            return 0;
        }
    }

    List<BookmarkGroup> read(Path path) throws Exception {
        var groups = new ArrayList<BookmarkGroup>();
        try (var input = Files.newInputStream(path)) {
            XMLStreamReader xml = XMLInputFactory.newInstance().createXMLStreamReader(input);
            try {
                @Nullable String groupName = null;
                long groupModified = 0;
                @Nullable List<Bookmark> bookmarks = null;
                while (xml.hasNext()) {
                    var event = xml.next();
                    if (event == XMLStreamConstants.START_ELEMENT && "Group".equals(xml.getLocalName())) {
                        groupName = xml.getAttributeValue(null, "name");
                        groupModified = readTime(xml);
                        bookmarks = new ArrayList<>();
                    } else if (event == XMLStreamConstants.START_ELEMENT && bookmarks != null
                            && "Bookmark".equals(xml.getLocalName())) {
                        bookmarks.add(new Bookmark(xml.getAttributeValue(null, "name"),
                                xml.getAttributeValue(null, "uri"), readTime(xml)));
                    } else if (event == XMLStreamConstants.END_ELEMENT && groupName != null && bookmarks != null
                            && "Group".equals(xml.getLocalName())) {
                        groups.add(new BookmarkGroup(groupName, bookmarks, groupModified));
                        groupName = null;
                        bookmarks = null;
                    }
                }
            } finally {
                xml.close();
            }
        }
        return groups;
    }
}
