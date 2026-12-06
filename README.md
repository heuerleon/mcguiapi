<h1 align="center">
  MC GUI API
</h1>

<div align="center">

[![JitPack](https://jitpack.io/v/heuerleon/mcguiapi.svg)](https://jitpack.io/#heuerleon/mcguiapi)
[![CodeQL](https://github.com/heuerleon/mcguiapi/actions/workflows/codeql-analysis.yml/badge.svg?branch=main)](https://github.com/heuerleon/mcguiapi/actions/workflows/codeql-analysis.yml)
[![Build](https://github.com/heuerleon/mcguiapi/actions/workflows/build.yml/badge.svg?branch=main)](https://github.com/heuerleon/mcguiapi/actions/workflows/build.yml)
[![pages-build-deployment](https://github.com/heuerleon/mcguiapi/actions/workflows/pages/pages-build-deployment/badge.svg?branch=gh-pages)](https://github.com/heuerleon/mcguiapi/actions/workflows/pages/pages-build-deployment)
[![License](https://img.shields.io:/github/license/heuerleon/mcguiapi)](LICENSE)

[![Java](https://img.shields.io/badge/Java-ED8B00?logo=openjdk&logoColor=fff)](https://openjdk.org/)
[![Gradle](https://img.shields.io/badge/Gradle-02303A?logo=gradle&logoColor=fff)](https://github.com/gradle/gradle)

<p align="center">

[Wiki](https://github.com/heuerleon/mcguiapi/wiki) •
[Docs](https://heuerleon.github.io/mcguiapi/)

</p>

</div>

## About
MC GUI API is an API for creating graphical user interfaces using inventories in minecraft.

## Adding MC GUI API to your dependencies
If you use Maven:
```xml
<repositories>
  <repository>
    <id>jitpack</id>
    <url>https://jitpack.io</url>
  </repository>
</repositories>

<dependencies>
  <dependency>
    <groupId>com.github.heuerleon</groupId>
    <artifactId>mcguiapi</artifactId>
    <version>v2.0.0</version>
  </dependency>
</dependencies>
```

If you use Gradle:
```groovy
repositories {
  maven {
    url 'https://jitpack.io'
  }
}

dependencies {
  implementation 'com.github.heuerleon:mcguiapi:v2.0.0'
}
```

Do not forget to shadow the dependency into your jar. This is not a standalone Minecraft plugin.
