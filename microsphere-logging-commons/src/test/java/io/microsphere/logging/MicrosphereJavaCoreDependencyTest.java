/*
 * Licensed to the Apache Software Foundation (ASF) under one or more
 * contributor license agreements.  See the NOTICE file distributed with
 * this work for additional information regarding copyright ownership.
 * The ASF licenses this file to You under the Apache License, Version 2.0
 * (the "License"); you may not use this file except in compliance with
 * the License.  You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package io.microsphere.logging;

import org.junit.jupiter.api.Test;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import java.nio.file.Path;


import static java.nio.file.Paths.get;
import static javax.xml.parsers.DocumentBuilderFactory.newInstance;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Checks that modules which require {@code microsphere-java-core} at runtime declare it as a regular
 * compile dependency, not as an optional dependency.
 *
 * @since 1.0.0
 */
class MicrosphereJavaCoreDependencyTest {

    private static final String[] MODULES = {
        "microsphere-logging-commons",
        "microsphere-java-logging",
        "microsphere-log4j",
        "microsphere-log4j2",
        "microsphere-logback",
        "microsphere-logging-test"
    };

    @Test
    void testMicrosphereJavaCoreIsNotOptional() throws Exception {
        final Path root = get("").toAbsolutePath().getParent();
        for (final String module : MODULES) {
            final Path pom = root.resolve(module).resolve("pom.xml");
            final Document document = newInstance().newDocumentBuilder().parse(pom.toFile());
            final NodeList dependencies = document.getElementsByTagName("dependency");
            boolean found = false;
            for (int i = 0; i < dependencies.getLength(); i++) {
                final Element dependency = (Element) dependencies.item(i);
                final NodeList artifacts = dependency.getElementsByTagName("artifactId");
                if (artifacts.getLength() == 0
                    || !"microsphere-java-core".equals(artifacts.item(0).getTextContent().trim())) {
                    continue;
                }
                found = true;
                final NodeList optionals = dependency.getElementsByTagName("optional");
                final boolean optional = optionals.getLength() > 0
                    && "true".equalsIgnoreCase(optionals.item(0).getTextContent().trim());
                assertFalse(optional, module + " must not declare microsphere-java-core as optional");
            }
            assertTrue(found, module + " must depend on microsphere-java-core");
        }
    }
}
