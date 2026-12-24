group "default" {
  targets = ["market", "server", "pay"]
}

target "market" {

  context = "./my-market-app"
  dockerfile = "Dockerfile"
  tags = ["ghcr.io/ism-ektb/shop-market-app:0.0.4"]
}

target "server" {

  context = "./auth-server"
  dockerfile = "Dockerfile"
  tags = ["ghcr.io/ism-ektb/shop-server-app:0.0.2"]
}

target "pay" {
  context = "./pay-app"
  dockerfile = "Dockerfile"
  tags = ["ghcr.io/ism-ektb/shop-pay-app:0.0.2"]
}
