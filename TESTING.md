# Testing Guide for Gitter CLI

## Running Tests

### Run all tests
```bash
mvn test
```

### Run a specific test class
```bash
mvn test -Dtest=InitCommandTest
```

### Run tests with verbose output
```bash
mvn test -X
```

### Run only integration tests
```bash
mvn test -Dtest=IntegrationTest
```

## Test Structure

```
src/test/java/com/example/gitter/
├── commands/
│   ├── InitCommandTest.java
│   ├── AddCommandTest.java
│   └── ...
└── IntegrationTest.java
```

## Test Coverage

### InitCommandTest
- ✅ Tests repository initialization
- ✅ Verifies .gitter directory creation
- ✅ Verifies subdirectories creation
- ✅ Verifies HEAD and index files
- ✅ Tests repository exists handling

### AddCommandTest
- ✅ Tests file staging
- ✅ Tests non-repository error
- ✅ Tests empty arguments error

### IntegrationTest
- ✅ Tests complete init → add → commit workflow
- ✅ Tests status command
- ✅ Tests log command
- ✅ Tests checkout command
- ✅ Tests reset command

## Writing New Tests

### Basic Test Structure
```java
@Test
void testFeature() throws Exception {
    // Given - setup
    initCommand.execute(new String[]{});

    // When - action
    addCommand.execute(new String[]{"file.txt"});

    // Then - verification
    assertTrue(Files.exists(tempDir.resolve(".gitter")));
}
```

### Using Temporary Directories
```java
@TempDir
Path tempDir;

@Test
void test() throws Exception {
    // Use tempDir for file operations
    Files.createFile(tempDir.resolve("test.txt"));
}
```

## Mocking Services

When testing commands that depend on services:

```java
@Mock
private StagingService stagingService;

@BeforeEach
void setUp() {
    MockitoAnnotations.openMocks(this);
    // Configure mocks
    when(stagingService.stageFiles(any())).thenReturn(1);
}
```

## Assertions

### File Existence
```java
assertTrue(Files.exists(path));
assertFalse(Files.exists(path));
```

### File Content
```java
String content = Files.readString(path);
assertEquals("expected", content);
```

### Exception Testing
```java
assertThrows(Exception.class, () -> {
    command.execute(args);
});
```

