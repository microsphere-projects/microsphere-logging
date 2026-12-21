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
import ch.qos.logback.classic.LoggerContext;
import io.microsphere.annotation.Nonnull;
import io.microsphere.annotation.Nullable;
import org.slf4j.ILoggerFactory;

import static ch.qos.logback.classic.Level.toLevel;
import static org.slf4j.LoggerFactory.getILoggerFactory;

/**
 * The Utilities class of Logback Logger
 *
 * @author <a href="mailto:mercyblitz@gmail.com">Mercy</a>
 * @see Logger
 * @since 1.0.0
 */
public abstract class LogbackUtils {

    static final LoggerContext loggerContext = requireLogbackContext(getILoggerFactory());

    private static LoggerContext requireLogbackContext(ILoggerFactory factory) {
        if (factory instanceof LoggerContext) {
            return (LoggerContext) factory;
        }
        throw new IllegalStateException("Logback is required as the active SLF4J binding, however the actual ILoggerFactory is: "
                + (factory == null ? "null" : factory.getClass().getName()));
    }

    /**
     * Get the LoggerContext
     *
     * @return LoggerContext , never be null
     */
    @Nonnull
    public static LoggerContext getLoggerContext() {
        return loggerContext;
    }

    /**
     * Get the Logger by specified name
     *
     * @param loggerName Logger name
     * @return Logger , may be null
     */
    @Nullable
    public static Logger getLogger(@Nonnull String loggerName) {
        return loggerContext.getLogger(loggerName);
    }

    /**
     * Get the Logger by the request class
     *
     * @param requestClass request class
     * @return Logger , may be null
     */
    @Nullable
    public static Logger getLogger(@Nonnull Class<?> requestClass) {
        return getLogger(requestClass.getName());
    }

    /**
     * Get the Level of Logger by the specified logger name
     *
     * @param loggerName Logger name
     * @return the Level of Logger , may be null
     */
    @Nullable
    public static Level getLevel(@Nonnull String loggerName) {
        Logger logger = getLogger(loggerName);
        return getLevel(logger);
    }

    /**
     * Get the Level of Logger
     *
     * @param logger Logger
     * @return the Level of Logger , may be null
     */
    @Nullable
    public static Level getLevel(@Nullable Logger logger) {
        Level level = null;
        if (logger != null) {
            level = logger.getLevel();
            if (level == null) {
                level = logger.getEffectiveLevel();
            }
        }
        return level;
    }

    /**
     * Set the Level of Logger by the specified logger name
     *
     * @param loggerName Logger name
     * @param levelName  level string; if it's <code>null</code>, the level of the logger will be removed
     *                   and the effective level will be inherited from its nearest ancestor
     * @throws IllegalArgumentException if {@code levelName} is not a valid level name
     */
    public static void setLoggerLevel(String loggerName, String levelName) {
        Logger logger = getLogger(loggerName);
        setLoggerLevel(logger, levelName);
    }

    /**
     * Set the Level of Logger
     *
     * @param logger      Logger
     * @param levelString level string; if it's <code>null</code>, the level of the logger will be removed
     *                    and the effective level will be inherited from its nearest ancestor
     * @throws IllegalArgumentException if {@code levelString} is not a valid level name
     */
    public static void setLoggerLevel(@Nullable Logger logger, @Nullable String levelString) {
        if (logger == null) {
            return;
        }
        if (levelString == null) {
            setLoggerLevel(logger, (Level) null);
            return;
        }
        Level level = toLevel(levelString, null);
        if (level == null) {
            throw new IllegalArgumentException("The level string '" + levelString + "' is invalid");
        }
        setLoggerLevel(logger, level);
    }

    /**
     * Set the Level of Logger
     *
     * @param logger Logger
     * @param level  level; if it's <code>null</code>, the effective level of the logger
     *               will be inherited from its nearest ancestor with a specific (non-null) level value
     */
    public static void setLoggerLevel(@Nullable Logger logger, @Nullable Level level) {
        if (logger != null) {
            logger.setLevel(level);
        }
    }

    /**
     * Get the Level String of Logger by the specified logger name
     *
     * @param loggerName Logger name
     * @return the Level String of Logger , may be null
     */
    @Nullable
    public static String getLevelString(@Nonnull String loggerName) {
        Logger logger = getLogger(loggerName);
        Level level = getLevel(logger);
        return getLevelString(level);
    }

    /**
     * Get the Level String of Logger
     *
     * @param level Level
     * @return the Level String of Logger , may be null
     */
    @Nullable
    public static String getLevelString(@Nullable Level level) {
        return level == null ? null : level.toString();
    }

    private LogbackUtils() {
    }
}
