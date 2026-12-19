// Theme, icons and generic components. Knows nothing about movies.
plugins {
    id("filmy.kmp.compose")
}

// Public, so feature presentation modules can use the shared fonts and strings.
compose.resources {
    publicResClass = true
}
