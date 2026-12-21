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
package io.microsphere.logging.log4j2.layout;

import io.microsphere.logging.log4j2.appender.InMemoryAppender;
import org.apache.logging.log4j.core.Appender;
import org.apache.logging.log4j.core.Layout;
import org.apache.logging.log4j.core.LogEvent;
import org.apache.logging.log4j.core.Logger;
import org.apache.logging.log4j.core.LoggerContext;
import org.apache.logging.log4j.core.appender.FileAppender;
import org.apache.logging.log4j.core.appender.RollingFileAppender;
import org.apache.logging.log4j.core.layout.ByteBufferDestination;

import java.io.Serializable;
import java.util.Map;
import java.util.Objects;

import static io.microsphere.collection.MapUtils.newHashMap;
import static io.microsphere.logging.log4j2.appender.InMemoryAppender.NAME;
import static org.apache.logging.log4j.core.layout.PatternLayout.newBuilder;

/**
 * Smart {@link Layout} to select {@link Layout} from {@link FileAppender} or {@link RollingFileAppender}
 * <p>
 * The mapping from logger name to the selected {@link Layout} is a snapshot taken at construction
 * time from the loggers present in the given {@link LoggerContext}. Events whose logger was
 * created (or reconfigured) after construction fall back to {@link #DEFAULT_LAYOUT}; create a new
 * instance to pick up configuration changes.
 *
 * @author <a href="mailto:mercyblitz@gmail.com">Mercy<a/>
 * @see Layout
 * @see FileAppender
 * @see RollingFileAppender
 * @see InMemoryAppender#NAME
 * @since 1.0.0
 */
public class SmartFileAppenderLayout<T extends Serializable> implements Layout<T> {

    /**
     * The fallback {@link Layout} when no file appender layout can be selected for a logger.
     */
    public static final Layout<String> DEFAULT_LAYOUT = newBuilder().withPattern("%m").build();

    private final Map<String, Layout<? extends Serializable>> loggerLayouts;

    /**
     * Creates a new {@link SmartFileAppenderLayout} that inspects the given {@link LoggerContext}
     * to select the appropriate delegating {@link Layout} per logger name.
     *
     * <h3>Example Usage</h3>
     * <pre>{@code
     *   LoggerContext context = (LoggerContext) LogManager.getContext(false);
     *   SmartFileAppenderLayout<?> layout = new SmartFileAppenderLayout<>(context);
     * }</pre>
     *
     * @param context the {@link LoggerContext} used to discover file appenders; must not be {@code null}
     * @throws NullPointerException if {@code context} is {@code null}
     */
    public SmartFileAppenderLayout(LoggerContext context) {
        this.loggerLayouts = initLoggerLayouts(context);
    }

    private static Map<String, Layout<? extends Serializable>> initLoggerLayouts(LoggerContext context) {
        Objects.requireNonNull(context, "The 'context' must not be null");
        Map<String, Layout<? extends Serializable>> loggerLayouts = newHashMap();
        for (Logger logger : context.getLoggers()) {
            String loggerName = logger.getName();
            Layout<? extends Serializable> layout = selectLayout(logger);
            loggerLayouts.put(loggerName, layout);
        }
        return loggerLayouts;
    }

    private static Layout<? extends Serializable> selectLayout(Logger logger) {
        Appender appender = selectAppender(logger);
        Layout<? extends Serializable> layout = appender == null ? null : appender.getLayout();
        return layout == null ? DEFAULT_LAYOUT : layout;
    }

    private static Appender selectAppender(Logger logger) {
        Appender targetAppender = selectAppender(logger, RollingFileAppender.class);
        if (targetAppender == null) {
            targetAppender = selectAppender(logger, FileAppender.class);
        }
        return targetAppender;
    }

    private static Appender selectAppender(Logger logger, Class<? extends Appender> appenderClass) {
        Appender targetAppender = null;
        Map<String, Appender> appendersMap = newHashMap(logger.getAppenders());
        appendersMap.remove(NAME);
        if (appendersMap.isEmpty()) {
            Logger parentLogger = logger.getParent();
            if (parentLogger != null) {
                targetAppender = selectAppender(parentLogger, appenderClass);
            }
        } else {
            for (Map.Entry<String, Appender> entry : appendersMap.entrySet()) {
                Appender appender = entry.getValue();
                if (appenderClass.isAssignableFrom(appender.getClass())) {
                    targetAppender = appender;
                    break;
                }
            }
        }

        return targetAppender;
    }

    /**
     * {@inheritDoc}
     *
     * <h3>Example Usage</h3>
     * <pre>{@code
     *   SmartFileAppenderLayout<?> layout = new SmartFileAppenderLayout<>(context);
     *   byte[] footer = layout.getFooter();
     * }</pre>
     */
    @Override
    public byte[] getFooter() {
        return DEFAULT_LAYOUT.getFooter();
    }

    /**
     * {@inheritDoc}
     *
     * <h3>Example Usage</h3>
     * <pre>{@code
     *   SmartFileAppenderLayout<?> layout = new SmartFileAppenderLayout<>(context);
     *   byte[] header = layout.getHeader();
     * }</pre>
     */
    @Override
    public byte[] getHeader() {
        return DEFAULT_LAYOUT.getHeader();
    }

    /**
     * {@inheritDoc}
     *
     * <h3>Example Usage</h3>
     * <pre>{@code
     *   SmartFileAppenderLayout<?> layout = new SmartFileAppenderLayout<>(context);
     *   byte[] bytes = layout.toByteArray(logEvent);
     * }</pre>
     */
    @Override
    public byte[] toByteArray(LogEvent event) {
        Layout<? extends Serializable> delegate = getDelegate(event);
        return delegate.toByteArray(event);
    }

    /**
     * {@inheritDoc}
     *
     * <h3>Example Usage</h3>
     * <pre>{@code
     *   SmartFileAppenderLayout<?> layout = new SmartFileAppenderLayout<>(context);
     *   Object serialized = layout.toSerializable(logEvent);
     * }</pre>
     */
    @SuppressWarnings("unchecked") // the selected file appender layout is assumed to serialize T
    @Override
    public T toSerializable(LogEvent event) {
        Layout<? extends Serializable> delegate = getDelegate(event);
        return (T) delegate.toSerializable(event);
    }

    /**
     * {@inheritDoc}
     *
     * <h3>Example Usage</h3>
     * <pre>{@code
     *   SmartFileAppenderLayout<?> layout = new SmartFileAppenderLayout<>(context);
     *   String contentType = layout.getContentType();
     * }</pre>
     */
    @Override
    public String getContentType() {
        return DEFAULT_LAYOUT.getContentType();
    }

    /**
     * {@inheritDoc}
     *
     * <h3>Example Usage</h3>
     * <pre>{@code
     *   SmartFileAppenderLayout<?> layout = new SmartFileAppenderLayout<>(context);
     *   Map<String, String> format = layout.getContentFormat();
     * }</pre>
     */
    @Override
    public Map<String, String> getContentFormat() {
        return DEFAULT_LAYOUT.getContentFormat();
    }

    /**
     * {@inheritDoc}
     *
     * <h3>Example Usage</h3>
     * <pre>{@code
     *   SmartFileAppenderLayout<?> layout = new SmartFileAppenderLayout<>(context);
     *   layout.encode(logEvent, destination);
     * }</pre>
     */
    @Override
    public void encode(LogEvent source, ByteBufferDestination destination) {
        Layout<? extends Serializable> delegate = getDelegate(source);
        delegate.encode(source, destination);
    }

    private Layout<? extends Serializable> getDelegate(LogEvent event) {
        String loggerName = event.getLoggerName();
        if (loggerName == null) {
            return DEFAULT_LAYOUT;
        }
        return this.loggerLayouts.getOrDefault(loggerName, DEFAULT_LAYOUT);
    }
}
