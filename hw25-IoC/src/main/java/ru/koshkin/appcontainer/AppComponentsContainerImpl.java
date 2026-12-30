package ru.koshkin.appcontainer;

import java.util.*;

import ru.koshkin.appcontainer.api.AppComponent;
import ru.koshkin.appcontainer.api.AppComponentsContainer;
import ru.koshkin.appcontainer.api.AppComponentsContainerConfig;

@SuppressWarnings("squid:S1068")
public class AppComponentsContainerImpl implements AppComponentsContainer {

    private final List<Object> appComponents = new ArrayList<>();
    private final Map<String, Object> appComponentsByName = new HashMap<>();

    public AppComponentsContainerImpl(Class<?> initialConfigClass) {
        processConfig(initialConfigClass);
    }

    private void processConfig(Class<?> configClass) {
        checkConfigClass(configClass);
        try {
            var constructor = configClass.getConstructor();
            constructor.setAccessible(true);
            var configClassObject = constructor.newInstance();
            var appComponentSortedMethods = Arrays.stream(configClass.getMethods())
                    .filter((method -> method.isAnnotationPresent(AppComponent.class)))
                    .sorted(Comparator.comparingInt(m -> m.getAnnotation(AppComponent.class).order()))
                    .toList();
            appComponentSortedMethods.forEach(method -> {
                method.setAccessible(true);
                var componentName = Optional.ofNullable(method.getAnnotation(AppComponent.class).name()).orElse(method.getName());
                if (appComponentsByName.containsKey(componentName))
                    throw new RuntimeException(String.format("AppComponent with name %s already exists in context", componentName));
                Object[] arguments = Arrays.stream(method.getParameters())
                        .map(parameter -> getAppComponent(parameter.getType()))
                        .toArray();
                Object component = null;
                try {
                    component = method.invoke(configClassObject, arguments);
                    appComponents.add(component);
                    appComponentsByName.put(componentName, component);
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            });
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

    }

    private void checkConfigClass(Class<?> configClass) {
        if (!configClass.isAnnotationPresent(AppComponentsContainerConfig.class)) {
            throw new IllegalArgumentException(String.format("Given class is not config %s", configClass.getName()));
        }
    }

    @Override
    public <C> C getAppComponent(Class<C> componentClass) {
        var components = appComponents.stream()
                .filter(componentClass::isInstance)
                .toList();
        if (components.isEmpty())
            throw new RuntimeException(String.format("AppComponent with class %s not found in context", componentClass.getSimpleName()));
        else if (components.size() > 1)
            throw new RuntimeException(String.format("More than one component with class %s not found in context", componentClass.getSimpleName()));
        else
            return (C) components.get(0);
    }

    @Override
    public <C> C getAppComponent(String componentName) {
        return (C) Optional.ofNullable(appComponentsByName.get(componentName))
                .orElseThrow(() -> new RuntimeException(String.format("AppComponent with name %s not found in context", componentName)));
    }
}
