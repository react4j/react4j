"""Paired compilation for packages with independent JVM and J2CL consumers."""

load("//third_party/java:rules.bzl", "j2cl_library", "java_library")

visibility(["//..."])

def java_j2cl_library(name, srcs, deps = [], java_deps = [], plugins = [], testonly = False):
    java_library(
        name = name + "_java",
        testonly = testonly,
        srcs = srcs,
        deps = java_deps,
        plugins = plugins,
    )
    j2cl_library(
        name = name,
        testonly = testonly,
        srcs = srcs,
        deps = deps,
        plugins = plugins,
        ide = False,
    )
