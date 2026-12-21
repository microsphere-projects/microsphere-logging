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
package io.microsphere.logging.test.jupiter.extension.logging;

import io.microsphere.logging.test.jupiter.LoggingLevelsClass;
import io.microsphere.logging.test.jupiter.LoggingLevelsTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.extension.ExecutableInvoker;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.TestInstances;
import org.junit.jupiter.api.function.ThrowingConsumer;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.Target;
import java.lang.reflect.Method;
import java.nio.file.Path;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;

import static java.lang.annotation.RetentionPolicy.RUNTIME;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * {@link LoggingLevelsExtension} Test for the {@code supports*} methods
 * that are not exercised by the regular annotation-driven test execution.
 *
 * @author <a href="mailto:mercyblitz@gmail.com">Mercy</a>
 * @see LoggingLevelsExtension
 * @since 1.0.0
 */
class LoggingLevelsExtensionTest {

    private final LoggingLevelsTestExtension extension = new LoggingLevelsTestExtension();

    private final LoggingLevelsClassExtension classExtension = new LoggingLevelsClassExtension();

    @LoggingLevelsClass(levels = "DEBUG")
    static class AnnotatedClass {
    }

    @MetaLoggingLevelsClass
    static class MetaAnnotatedClass {
    }

    static class PlainClass {
    }

    @Retention(RUNTIME)
    @Target({ElementType.TYPE, ElementType.METHOD})
    @LoggingLevelsClass(levels = "DEBUG")
    @interface MetaLoggingLevelsClass {
    }

    @Retention(RUNTIME)
    @Target(ElementType.METHOD)
    @LoggingLevelsTest(levels = "DEBUG")
    @interface MetaLoggingLevelsTest {
    }

    @LoggingLevelsTest(levels = "DEBUG")
    void annotatedMethod() {
    }

    @MetaLoggingLevelsTest
    void metaAnnotatedMethod() {
    }

    void plainMethod() {
    }

    @Test
    void testSupportsClassTemplate() {
        assertTrue(classExtension.supportsClassTemplate(context(AnnotatedClass.class, null)),
                "a class annotated with @LoggingLevelsClass must be supported");
        assertTrue(classExtension.supportsClassTemplate(context(MetaAnnotatedClass.class, null)),
                "a class annotated with a meta-annotation of @LoggingLevelsClass must be supported");
        assertFalse(classExtension.supportsClassTemplate(context(PlainClass.class, null)),
                "a class without the annotation must not be supported");
        assertFalse(classExtension.supportsClassTemplate(context(null, null)),
                "a context without a test class must not be supported");
    }

    @Test
    void testSupportsTestTemplate() throws Exception {
        assertTrue(extension.supportsTestTemplate(context(null, method("annotatedMethod"))),
                "a method annotated with @LoggingLevelsTest must be supported");
        assertTrue(extension.supportsTestTemplate(context(null, method("metaAnnotatedMethod"))),
                "a method annotated with a meta-annotation of @LoggingLevelsTest must be supported");
        assertFalse(extension.supportsTestTemplate(context(null, method("plainMethod"))),
                "a method without the annotation must not be supported");
        assertFalse(extension.supportsTestTemplate(context(null, null)),
                "a context without a test method must not be supported");
    }

    private static Method method(String name) throws NoSuchMethodException {
        return LoggingLevelsExtensionTest.class.getDeclaredMethod(name);
    }

    /**
     * Minimal {@link ExtensionContext} stub that only carries a test class and a test method.
     */
    private static ExtensionContext context(Class<?> testClass, Method testMethod) {
        return new ExtensionContext() {

            @Override
            public Optional<ExtensionContext> getParent() {
                return Optional.empty();
            }

            @Override
            public ExtensionContext getRoot() {
                return this;
            }

            @Override
            public String getUniqueId() {
                return "[test:stub]";
            }

            @Override
            public String getDisplayName() {
                return "stub";
            }

            @Override
            public Set<String> getTags() {
                return Collections.emptySet();
            }

            @Override
            public Optional<java.lang.reflect.AnnotatedElement> getElement() {
                return Optional.empty();
            }

            @Override
            public Optional<Class<?>> getTestClass() {
                return Optional.ofNullable(testClass);
            }

            @Override
            public List<Class<?>> getEnclosingTestClasses() {
                return Collections.emptyList();
            }

            @Override
            public Optional<TestInstance.Lifecycle> getTestInstanceLifecycle() {
                return Optional.empty();
            }

            @Override
            public Optional<Object> getTestInstance() {
                return Optional.empty();
            }

            @Override
            public Optional<TestInstances> getTestInstances() {
                return Optional.empty();
            }

            @Override
            public Optional<Method> getTestMethod() {
                return Optional.ofNullable(testMethod);
            }

            @Override
            public Optional<Throwable> getExecutionException() {
                return Optional.empty();
            }

            @Override
            public Optional<String> getConfigurationParameter(String key) {
                return Optional.empty();
            }

            @Override
            public <T> Optional<T> getConfigurationParameter(String key, Function<? super String, ? extends T> transformer) {
                return Optional.empty();
            }

            @Override
            public void publishReportEntry(java.util.Map<String, String> map) {
            }

            @Override
            public void publishFile(String name, org.junit.jupiter.api.MediaType mediaType, ThrowingConsumer<Path> action) {
            }

            @Override
            public void publishDirectory(String name, ThrowingConsumer<Path> action) {
            }

            @Override
            public Store getStore(Namespace namespace) {
                return null;
            }

            @Override
            public Store getStore(StoreScope scope, Namespace namespace) {
                return null;
            }

            @Override
            public org.junit.jupiter.api.parallel.ExecutionMode getExecutionMode() {
                return org.junit.jupiter.api.parallel.ExecutionMode.SAME_THREAD;
            }

            @Override
            public ExecutableInvoker getExecutableInvoker() {
                return null;
            }
        };
    }
}
