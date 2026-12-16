# Termdle

A Wordle clone in Java Swing. Play it in the browser: https://natewbrooks.github.io/termdle/

## Run

```bash
javac *.java
java Main
```

## Update the web version

The page in `docs/` runs the same Java code through [CheerpJ](https://cheerpj.com).

```bash
javac --release 8 -d out *.java && cp *.txt out/
jar cfe docs/termdle.jar Main -C out .
```
