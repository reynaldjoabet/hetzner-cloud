package configs

class HetznerConfigSpec extends munit.FunSuite {

  private val secret = "LRK9DAWQ1ZAEFSrCNEEzLCUwhYX1U3g7wMg4dTlkkDC96fyDuyJ39nVbVjCKSDfj"

  test("printing the config never shows the API token") {
    val config = HetznerConfig(token = ApiToken(secret))
    assert(!config.toString.contains(secret), config.toString)
    assert(config.toString.contains("ApiToken(<redacted>)"), config.toString)
  }

  test("the token's value is still available to the client") {
    assertEquals(ApiToken(secret).value, secret)
  }
}
