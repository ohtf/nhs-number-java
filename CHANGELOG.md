# Changelog

## 0.1.0

- First Java release candidate for Java 17 and later. Standardises, validates and classifies NHS-family identifiers with no runtime dependencies.
- Checks Scottish CHI dates and accepts Modulus 10 as an alternative to Modulus 11 for CHI by default.
- Checks the public Java API against the [shared Python conformance fixture](src/test/resources/conformance/README.md).
