group "default" {
  targets = ["market", "server", "pay"]
}

target "market" {

  context = "./my-market-app"
  dockerfile = "Dockerfile"
  tags = ["shop-market-app:0.0.1"]
}

target "server" {
  context = "./auth-server"
  dockerfile = "Dockerfile"
  tags = ["shop-server-app:0.0.1"]
}

target "pay" {
  context = "./pay-app"
  dockerfile = "Dockerfile"
  tags = ["shop-pay-app:0.0.2"]
}
