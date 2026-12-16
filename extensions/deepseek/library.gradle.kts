dependencies {
    add("compileOnly", project(":extensions:shared"))
    add("testImplementation", project(":extensions:shared"))
    add("testImplementation", testFixtures(project(":extensions:shared")))
}
