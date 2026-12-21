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
package io.microsphere.logging.log4j2.appender;

import io.microsphere.annotation.ConfigurationProperty;
import org.apache.logging.log4j.core.AbstractLifeCycle;
import org.apache.logging.log4j.core.Appender;
import org.apache.logging.log4j.core.ErrorHandler;
import org.apache.logging.log4j.core.Layout;
import org.apache.logging.log4j.core.LogEvent;
import org.apache.logging.log4j.status.StatusLogger;

import java.io.Serializable;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;

import static io.microsphere.annotation.ConfigurationProperty.SYSTEM_PROPERTIES_SOURCE;
import static io.microsphere.logging.log4j2.constants.PropertyConstants.MICROSPHERE_LOG4J2_APPENDER_PROPERTY_NAME_PREFIX;
import static io.microsphere.logging.log4j2.util.Log4j2Utils.findAppender;
import static java.lang.Integer.parseInt;
import static java.lang.System.getProperty;

/**
 * In-Memory {@link Appender} records any {@link LogEvent}
 *
 * @author <a href="mailto:mercyblitz@gmail.com">Mercy</a>
 * @see Appender
 * @since 1.0.0
 */
public class InMemoryAppender extends AbstractLifeCycle implements Appender {

    /**
     * The name of {@link InMemoryAppender}
     */
    public static final String NAME = "InMemory";

    /**
     * The property name prefix of {@link InMemoryAppender}: "microsphere.logging.log4j2.appender.in-memory."
     */
    public static final String PROPERTY_NAME_PREFIX = MICROSPHERE_LOG4J2_APPENDER_PROPERTY_NAME_PREFIX + "in-memory.";

    /**
     * The property name of the maximum capacity of log events: "microsphere.logging.log4j2.appender.in-memory.max-capacity"
     */
    public static final String LOG_EVENTS_MAX_CAPACITY_PROPERTY_NAME = PROPERTY_NAME_PREFIX + "max-capacity";

    /**
     * The default value of the maximum capacity of log events: "99999"
     */
    public static final String DEFAULT_LOG_EVENTS_MAX_CAPACITY = "99999";

    /**
     * The recorded log events, kept in insertion order. The queue is guarded by {@link #mutex}
     * so that the capacity check and the eviction are atomic, and membership is determined by
     * insertion identity rather than the events' timestamps (distinct events with identical
     * timestamps must not be treated as duplicates).
     */
    private final ArrayDeque<LogEvent> logEvents = new ArrayDeque<>();

    /**
     * The mutex guarding {@link #logEvents} mutations (append / transfer / stop).
     */
    private final Object mutex = new Object();

    /**
     * The maximum capacity of log events to be recorded in memory. When the capacity is exceeded, the oldest log event will be evicted.
     */
    @ConfigurationProperty(
            name = LOG_EVENTS_MAX_CAPACITY_PROPERTY_NAME,
            type = int.class,
            defaultValue = DEFAULT_LOG_EVENTS_MAX_CAPACITY,
            source = SYSTEM_PROPERTIES_SOURCE
    )
    private volatile int maxCapacity = parseMaxCapacity();

    /**
     * Parses the maximum capacity from the system property
     * {@value #LOG_EVENTS_MAX_CAPACITY_PROPERTY_NAME}, falling back to the
     * {@value #DEFAULT_LOG_EVENTS_MAX_CAPACITY} default (with a status-log warning) when the
     * property value is not a valid integer - instead of failing class initialization.
     */
    private static int parseMaxCapacity() {
        String value = getProperty(LOG_EVENTS_MAX_CAPACITY_PROPERTY_NAME, DEFAULT_LOG_EVENTS_MAX_CAPACITY);
        try {
            return parseInt(value);
        } catch (NumberFormatException e) {
            StatusLogger.getLogger().warn("Invalid value '{}' for the property '{}', the default '{}' will be taken",
                    value, LOG_EVENTS_MAX_CAPACITY_PROPERTY_NAME, DEFAULT_LOG_EVENTS_MAX_CAPACITY);
            return parseInt(DEFAULT_LOG_EVENTS_MAX_CAPACITY);
        }
    }

    /**
     * Sets the maximum capacity of log events to be recorded in memory. When the capacity is exceeded, the oldest log event will be evicted.
     *
     * <h3>Example Usage</h3>
     * <pre>{@code
     *   InMemoryAppender appender = new InMemoryAppender();
     *   appender.setMaxCapacity(1000);
     * }</pre>
     *
     * @param maxCapacity the maximum capacity of log events
     */
    public void setMaxCapacity(int maxCapacity) {
        this.maxCapacity = maxCapacity;
    }

    /**
     * Returns the maximum capacity of log events to be recorded in memory.
     *
     * <h3>Example Usage</h3>
     * <pre>{@code
     *   InMemoryAppender appender = new InMemoryAppender();
     *   int capacity = appender.getMaxCapacity();
     * }</pre>
     *
     * @return the maximum capacity of log events
     */
    public int getMaxCapacity() {
        return maxCapacity;
    }

    /**
     * Appends the given {@link LogEvent} to the in-memory collection.
     *
     * <h3>Example Usage</h3>
     * <pre>{@code
     *   InMemoryAppender appender = new InMemoryAppender();
     *   appender.start();
     *   LogEvent event = Log4jLogEvent.newBuilder()
     *       .setLoggerName("test.logger")
     *       .setLevel(Level.INFO)
     *       .setMessage(new SimpleMessage("hello"))
     *       .build();
     *   appender.append(event);
     * }</pre>
     *
     * @param event the {@link LogEvent} to record
     */
    @Override
    public void append(LogEvent event) {
        if (event == null || !isStarted()) {
            // Ignore events when the appender is not started (or already stopped)
            return;
        }
        if (maxCapacity < 1) {
            return;
        }
        synchronized (mutex) {
            // Evict the oldest events while at (or above) capacity - the loop also handles
            // a capacity that was shrunk after events were recorded
            while (!logEvents.isEmpty() && logEvents.size() >= maxCapacity) {
                logEvents.pollFirst();
            }
            logEvents.addLast(event);
        }
    }

    /**
     * Returns the name of this appender, which is {@value #NAME}.
     *
     * <h3>Example Usage</h3>
     * <pre>{@code
     *   InMemoryAppender appender = new InMemoryAppender();
     *   String name = appender.getName(); // "InMemory"
     * }</pre>
     *
     * @return the constant name {@value #NAME}
     *
     */
    @Override
    public String getName() {
        return NAME;
    }

    /**
     * Returns {@code null} because this appender does not use a {@link Layout}.
     *
     * <h3>Example Usage</h3>
     * <pre>{@code
     *   InMemoryAppender appender = new InMemoryAppender();
     *   Layout<?> layout = appender.getLayout(); // null
     * }</pre>
     *
     * @return always {@code null}
     *
     */
    @Override
    public Layout<? extends Serializable> getLayout() {
        return null;
    }

    /**
     * Returns {@code false} because this appender does not silently ignore exceptions.
     *
     * <h3>Example Usage</h3>
     * <pre>{@code
     *   InMemoryAppender appender = new InMemoryAppender();
     *   boolean ignore = appender.ignoreExceptions(); // false
     * }</pre>
     *
     * @return always {@code false}
     *
     */
    @Override
    public boolean ignoreExceptions() {
        return false;
    }

    /**
     * Returns {@code null} because this appender does not use an {@link ErrorHandler}.
     *
     * <h3>Example Usage</h3>
     * <pre>{@code
     *   InMemoryAppender appender = new InMemoryAppender();
     *   ErrorHandler handler = appender.getHandler(); // null
     * }</pre>
     *
     * @return always {@code null}
     *
     */
    @Override
    public ErrorHandler getHandler() {
        return null;
    }

    /**
     * No-op: this appender does not support setting an {@link ErrorHandler}.
     *
     * <h3>Example Usage</h3>
     * <pre>{@code
     *   InMemoryAppender appender = new InMemoryAppender();
     *   appender.setHandler(null); // no-op
     * }</pre>
     *
     * @param handler ignored
     *
     */
    @Override
    public void setHandler(ErrorHandler handler) {
    }

    /**
     * Initializes the appender lifecycle.
     *
     * <h3>Example Usage</h3>
     * <pre>{@code
     *   InMemoryAppender appender = new InMemoryAppender();
     *   appender.initialize();
     * }</pre>
     */
    @Override
    public void initialize() {
        super.initialize();
    }

    /**
     * Starts the appender lifecycle.
     *
     * <h3>Example Usage</h3>
     * <pre>{@code
     *   InMemoryAppender appender = new InMemoryAppender();
     *   appender.start();
     *   // appender is now ready to record events
     * }</pre>
     */
    @Override
    public void start() {
        super.start();
    }

    /**
     * Stops the appender lifecycle and clears all recorded {@link LogEvent} instances.
     *
     * <h3>Example Usage</h3>
     * <pre>{@code
     *   InMemoryAppender appender = new InMemoryAppender();
     *   appender.start();
     *   appender.append(event);
     *   appender.stop(); // clears buffered events
     * }</pre>
     */
    @Override
    public void stop() {
        super.stop();
        synchronized (mutex) {
            this.logEvents.clear();
        }
    }

    /**
     * Transfer all log events to another {@link Appender}
     *
     * <h3>Example Usage</h3>
     * <pre>{@code
     *   InMemoryAppender source = new InMemoryAppender();
     *   source.start();
     *   source.append(event);
     *   FileAppender target = ...;
     *   source.transfer(target);
     * }</pre>
     *
     * @param appender another {@link Appender}
     *
     */
    public void transfer(Appender appender) {
        if (appender == null) {
            return;
        }
        List<LogEvent> events;
        synchronized (mutex) {
            if (logEvents.isEmpty()) {
                return;
            }
            events = new ArrayList<>(logEvents);
            logEvents.clear();
        }
        for (LogEvent logEvent : events) {
            appender.append(logEvent);
        }
    }

    /**
     * Finds and returns the {@link InMemoryAppender} registered in the current Log4j2 configuration,
     * or {@code null} if none is registered.
     *
     * <h3>Example Usage</h3>
     * <pre>{@code
     *   InMemoryAppender appender = InMemoryAppender.findInMemoryAppender();
     *   if (appender != null) {
     *     appender.transfer(anotherAppender);
     *   }
     * }</pre>
     *
     * @return the registered {@link InMemoryAppender}, or {@code null} if not found
     *
     */
    public static InMemoryAppender findInMemoryAppender() {
        return findAppender(NAME);
    }
}
