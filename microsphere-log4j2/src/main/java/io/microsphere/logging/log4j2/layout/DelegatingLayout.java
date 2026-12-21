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

import org.apache.logging.log4j.core.Layout;
import org.apache.logging.log4j.core.LogEvent;
import org.apache.logging.log4j.core.layout.ByteBufferDestination;

import java.io.Serializable;
import java.util.Map;
import java.util.Objects;

/**
 * Delegating {@link Layout}
 *
 * @author <a href="mailto:mercyblitz@gmail.com">Mercy<a/>
 * @see Layout
 * @since 1.0.0
 */
public class DelegatingLayout<T extends Serializable> implements Layout<T> {

    private volatile Layout<T> delegate;

    /**
     * Creates a new {@link DelegatingLayout} wrapping the given delegate {@link Layout}.
     *
     * <h3>Example Usage</h3>
     * <pre>{@code
     *   Layout<String> patternLayout = PatternLayout.newBuilder().withPattern("%m").build();
     *   DelegatingLayout<String> layout = new DelegatingLayout<>(patternLayout);
     * }</pre>
     *
     * @param delegate the {@link Layout} to delegate to; must not be {@code null}
     * @throws NullPointerException if {@code delegate} is {@code null}
     */
    public DelegatingLayout(Layout<T> delegate) {
        this.delegate = Objects.requireNonNull(delegate, "The 'delegate' must not be null");
    }

    /**
     * Creates a new {@link DelegatingLayout} with no delegate set. The delegate must be
     * provided via {@link #setDelegate(Layout)} before use.
     *
     * <h3>Example Usage</h3>
     * <pre>{@code
     *   DelegatingLayout<String> layout = new DelegatingLayout<>();
     *   layout.setDelegate(PatternLayout.newBuilder().withPattern("%m").build());
     * }</pre>
     *
     * @throws IllegalStateException if any method is invoked before the delegate is set
     */
    public DelegatingLayout() {
    }

    private Layout<T> requiredDelegate() {
        Layout<T> delegate = this.delegate;
        if (delegate == null) {
            throw new IllegalStateException("The 'delegate' Layout has not been set");
        }
        return delegate;
    }

    /**
     * {@inheritDoc}
     *
     * <h3>Example Usage</h3>
     * <pre>{@code
     *   DelegatingLayout<?> layout = new DelegatingLayout<>(delegate);
     *   byte[] footer = layout.getFooter();
     * }</pre>
     */
    @Override
    public byte[] getFooter() {
        return requiredDelegate().getFooter();
    }

    /**
     * {@inheritDoc}
     *
     * <h3>Example Usage</h3>
     * <pre>{@code
     *   DelegatingLayout<?> layout = new DelegatingLayout<>(delegate);
     *   byte[] header = layout.getHeader();
     * }</pre>
     */
    @Override
    public byte[] getHeader() {
        return requiredDelegate().getHeader();
    }

    /**
     * {@inheritDoc}
     *
     * <h3>Example Usage</h3>
     * <pre>{@code
     *   DelegatingLayout<?> layout = new DelegatingLayout<>(delegate);
     *   byte[] bytes = layout.toByteArray(logEvent);
     * }</pre>
     */
    @Override
    public byte[] toByteArray(LogEvent event) {
        return requiredDelegate().toByteArray(event);
    }

    /**
     * {@inheritDoc}
     *
     * <h3>Example Usage</h3>
     * <pre>{@code
     *   DelegatingLayout<?> layout = new DelegatingLayout<>(delegate);
     *   Object serialized = layout.toSerializable(logEvent);
     * }</pre>
     */
    @Override
    public T toSerializable(LogEvent event) {
        return requiredDelegate().toSerializable(event);
    }

    /**
     * {@inheritDoc}
     *
     * <h3>Example Usage</h3>
     * <pre>{@code
     *   DelegatingLayout<?> layout = new DelegatingLayout<>(delegate);
     *   String contentType = layout.getContentType();
     * }</pre>
     */
    @Override
    public String getContentType() {
        return requiredDelegate().getContentType();
    }

    /**
     * {@inheritDoc}
     *
     * <h3>Example Usage</h3>
     * <pre>{@code
     *   DelegatingLayout<?> layout = new DelegatingLayout<>(delegate);
     *   Map<String, String> format = layout.getContentFormat();
     * }</pre>
     */
    @Override
    public Map<String, String> getContentFormat() {
        return requiredDelegate().getContentFormat();
    }

    /**
     * {@inheritDoc}
     *
     * <h3>Example Usage</h3>
     * <pre>{@code
     *   DelegatingLayout<?> layout = new DelegatingLayout<>(delegate);
     *   layout.encode(logEvent, destination);
     * }</pre>
     */
    @Override
    public void encode(LogEvent source, ByteBufferDestination destination) {
        requiredDelegate().encode(source, destination);
    }

    /**
     * Returns the underlying delegate {@link Layout}.
     *
     * <h3>Example Usage</h3>
     * <pre>{@code
     *   DelegatingLayout<String> layout = new DelegatingLayout<>(patternLayout);
     *   Layout<String> delegate = layout.getDelegate();
     * }</pre>
     *
     * @return the delegate {@link Layout}
     *
     */
    public Layout<T> getDelegate() {
        return delegate;
    }

    /**
     * Sets a new delegate {@link Layout}.
     *
     * <h3>Example Usage</h3>
     * <pre>{@code
     *   DelegatingLayout<String> layout = new DelegatingLayout<>();
     *   layout.setDelegate(PatternLayout.newBuilder().withPattern("%d %m").build());
     * }</pre>
     *
     * @param delegate the new delegate {@link Layout}; must not be {@code null}
     * @throws NullPointerException if {@code delegate} is {@code null}
     *
     */
    public void setDelegate(Layout<T> delegate) {
        this.delegate = Objects.requireNonNull(delegate, "The 'delegate' must not be null");
    }
}
