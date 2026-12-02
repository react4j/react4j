"""Public React4j build rules, macros and providers."""

load("//css:defs.bzl", _WebBundleInfo = "WebBundleInfo", _css_bundle = "css_bundle", _css_compiled_provider = "css_compiled_provider", _css_js_binary = "css_js_binary", _css_sources = "css_sources", _web_assets = "web_assets", _web_bundle = "web_bundle")
load("//tools/browser:rules.bzl", _BrowserApplicationInfo = "BrowserApplicationInfo", _browser_application = "browser_application", _browser_application_variant = "browser_application_variant", _browser_test = "browser_test")
load("//tools/webtesting:browser.bzl", _browser_files = "browser_files")

visibility("public")

WebBundleInfo = _WebBundleInfo
css_bundle = _css_bundle
css_js_binary = _css_js_binary
css_sources = _css_sources
css_compiled_provider = _css_compiled_provider
web_assets = _web_assets
web_bundle = _web_bundle

BrowserApplicationInfo = _BrowserApplicationInfo
browser_application = _browser_application
browser_application_variant = _browser_application_variant
browser_files = _browser_files
browser_test = _browser_test
