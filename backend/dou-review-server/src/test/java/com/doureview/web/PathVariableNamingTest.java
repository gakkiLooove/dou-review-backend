package com.doureview.web;

import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.ClassPathScanningCandidateComponentProvider;
import org.springframework.core.type.filter.AnnotationTypeFilter;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.lang.reflect.Method;
import java.lang.reflect.Parameter;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;

class PathVariableNamingTest {

    @Test
    void allPathVariablesDeclareExplicitNames() throws ClassNotFoundException {
        ClassPathScanningCandidateComponentProvider scanner = new ClassPathScanningCandidateComponentProvider(false);
        scanner.addIncludeFilter(new AnnotationTypeFilter(RestController.class));

        List<String> unnamedPathVariables = new ArrayList<>();
        int pathVariableCount = 0;

        for (var beanDefinition : scanner.findCandidateComponents("com.doureview")) {
            Class<?> controllerClass = Class.forName(beanDefinition.getBeanClassName());
            for (Method method : controllerClass.getDeclaredMethods()) {
                for (Parameter parameter : method.getParameters()) {
                    PathVariable pathVariable = parameter.getAnnotation(PathVariable.class);
                    if (pathVariable == null) {
                        continue;
                    }
                    pathVariableCount++;
                    if (!StringUtils.hasText(pathVariable.value()) && !StringUtils.hasText(pathVariable.name())) {
                        unnamedPathVariables.add(controllerClass.getName() + "#" + method.getName() + "(" + parameter.getName() + ")");
                    }
                }
            }
        }

        assertTrue(pathVariableCount > 0, "Expected to find controller @PathVariable parameters");
        assertTrue(unnamedPathVariables.isEmpty(), () -> "Unnamed @PathVariable parameters: " + unnamedPathVariables);
    }
}
