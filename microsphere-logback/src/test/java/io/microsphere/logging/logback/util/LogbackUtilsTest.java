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

package io.microsphere.logging.logback.util;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import org.junit.jupiter.api.Test;
import org.slf4j.ILoggerFactory;

import static ch.qos.logback.classic.Level.INFO;
import static ch.qos.logback.classic.Level.TRACE;
import static io.microsphere.logging.logback.util.LogbackUtils.getLevel;
import static io.microsphere.logging.logback.util.LogbackUtils.getLevelString;
import static io.microsphere.logging.logback.util.LogbackUtils.getLogger;
import static io.microsphere.logging.logback.util.LogbackUtils.getLoggerContext;
import static io.microsphere.logging.logback.util.LogbackUtils.requireLogbackContext;
import static io.microsphere.logging.logback.util.LogbackUtils.setLoggerLevel;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.slf4j.LoggerFactory.getILoggerFactory;

/**
 * {@link LogbackUtils} Test
 *
 * @author <a href="mailto:mercyblitz@gmail.com">Mercy</a>
 * @see LogbackUtils
 * @since 1.0.0
 */
class LogbackUtilsTest {

    @Test
    void testGetLoggerContext() {
        assertSame(getILoggerFactory(), getLoggerContext());
    }

    @Test
    void testGetLogger() {
        assertNotNull(getLogger("test"));
        assertNotNull(getLogger(LogbackUtilsTest.class));
        assertThrows(NullPointerException.class, () -> getLogger((Class<?>) null));
        assertThrows(IllegalArgumentException.class, () -> getLogger((String) null));
    }

    @Test
    void testGetLevel() {
        assertNull(getLevel((Logger) null));
        assertEquals(TRACE, getLevel("io.microsphere.logging.logback.util.LoggerUtils"));
        assertEquals(TRACE, getLevel("io.microsphere.logging.logback.util"));
        assertEquals(TRACE, getLevel("io.microsphere.logging.logback"));
        assertEquals(TRACE, getLevel("io.microsphere.logging"));
        assertEquals(TRACE, getLevel("io.microsphere"));
        assertEquals(INFO, getLevel("io"));
    }

    @Test
    void testGetLevelString() {
        assertNull(getLevelString((Level) null));
        assertEquals("INFO", getLevelString(INFO));
        assertEquals("TRACE", getLevelString(TRACE));
    }

    @Test
    void testSetLoggerLevel() {
        setLoggerLevel((Logger) null, "DEBUG");
        setLoggerLevel((Logger) null, (String) null);
        setLoggerLevel((Logger) null, Level.DEBUG);
        assertLoggerLevel("io.microsphere.logging.logback.util.LoggerUtils", "DEBUG");
    }

    @Test
    void testRequireLogbackContext() {
        // The active SLF4J binding is Logback in the test environment
        assertSame(getLoggerContext(), requireLogbackContext(getILoggerFactory()));

        // A non-Logback ILoggerFactory must fail fast with a descriptive message
        ILoggerFactory nonLogbackFactory = name -> null;
        IllegalStateException error = assertThrows(IllegalStateException.class,
                () -> requireLogbackContext(nonLogbackFactory));
        assertTrue(error.getMessage().contains(nonLogbackFactory.getClass().getName()));

        // A null factory must fail fast as well
        error = assertThrows(IllegalStateException.class, () -> requireLogbackContext(null));
        assertTrue(error.getMessage().contains("null"));
    }

    @Test
    void testSetLoggerLevelWithNullAndInvalidLevelString() {
        String loggerName = "io.microsphere.logging.logback.util.LoggerUtils";
        Logger logger = getLogger(loggerName);
        Level oldLevel = logger.getLevel();
        try {
            // null level string -> the level is inherited from the nearest ancestor
            setLoggerLevel(logger, (String) null);
            assertNull(logger.getLevel());
            assertEquals(TRACE, getLevel(loggerName));

            setLoggerLevel(logger, "ERROR");
            assertEquals(Level.ERROR, logger.getLevel());

            // invalid level string -> IllegalArgumentException
            assertThrows(IllegalArgumentException.class, () -> setLoggerLevel(logger, "BOGUS"));
        } finally {
            logger.setLevel(oldLevel);
        }
    }

    void assertLoggerLevel(String loggerName, String levelString) {
        String oldLevel = getLevelString(loggerName);
        setLoggerLevel(loggerName, levelString);
        assertEquals(levelString, getLevelString(loggerName));
        setLoggerLevel(loggerName, oldLevel);
    }
}
