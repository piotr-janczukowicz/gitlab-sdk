package io.github.piotr_janczukowicz.gitlab.sdk.wire;

import static io.github.piotr_janczukowicz.util.ValidationUtils.requireNonNull;

import io.github.piotr_janczukowicz.http.HttpMethod;

public record WireCall(String name, WireAction action, HttpMethod method, String path) {

    public WireCall {
        requireNonNull(name, "name");
        requireNonNull(action, "action");
        requireNonNull(method, "method");
        requireNonNull(path, "path");
    }

    public static WireCall get(final String name, final String path, final WireAction action) {
        return new WireCall(name, action, HttpMethod.GET, path);
    }

    public static WireCall post(final String name, final String path, final WireAction action) {
        return new WireCall(name, action, HttpMethod.POST, path);
    }

    public static WireCall put(final String name, final String path, final WireAction action) {
        return new WireCall(name, action, HttpMethod.PUT, path);
    }

    public static WireCall patch(final String name, final String path, final WireAction action) {
        return new WireCall(name, action, HttpMethod.PATCH, path);
    }

    public static WireCall delete(final String name, final String path, final WireAction action) {
        return new WireCall(name, action, HttpMethod.DELETE, path);
    }

    @Override
    public String toString() {
        return name;
    }
}
