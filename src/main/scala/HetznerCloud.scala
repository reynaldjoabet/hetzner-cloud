import clients.*
import hcloud.api.*
import hcloud.models.*
import hcloud.models.*
import hcloud.models.PrimaryZoneEnums.Mode

import java.time.OffsetDateTime
import java.util.UUID
object HetznerCloud extends App {

  println("Hello, Hetzner Cloud!")

  val webserverrules = List(
    Rule(
      direction = RuleEnums.Direction.in,
      protocol = RuleEnums.Protocol.tcp,
      description = Some("Allow http traffic"),
      destinationIps = None,
      port = Some("80"),
      sourceIps = None
    ),
    Rule(
      direction = RuleEnums.Direction.out,
      protocol = RuleEnums.Protocol.tcp,
      description = Some("Allow https traffic"),
      destinationIps = None,
      port = Some("443"),
      sourceIps = Some(List("0.0.0.0/0"))
    )
  )

  val createFirewallRequest =
    CreateFirewallRequest(name = "web server", rules = Some(webserverrules))

  val sshrules = Rule(
    direction = RuleEnums.Direction.in,
    protocol = RuleEnums.Protocol.tcp,
    description = Some("Allow ssh traffic"),
    destinationIps = None,
    port = Some("22"),
    sourceIps = Some(List("0.0.0.0/0"))
  )

  val ssh =
    CreateFirewallRequest(name = "ssh", rules = Some(List(sshrules)))
  val postgresrules = List(
    Rule(
      direction = RuleEnums.Direction.in,
      protocol = RuleEnums.Protocol.tcp,
      description = Some("Allow postgresql traffic"),
      destinationIps = None,
      port = Some("5432"),
      sourceIps = Some(List("0.0.0.0/0"))
    )
  )

  val postgres =
    CreateFirewallRequest(name = "postgres", rules = Some(postgresrules))

  val redisrules = List(
    Rule(
      direction = RuleEnums.Direction.in,
      protocol = RuleEnums.Protocol.tcp,
      description = Some("Allow redis traffic"),
      destinationIps = None,
      port = Some("6379"),
      sourceIps = Some(List("0.0.0.0/0"))
    )
  )
  val redis =
    CreateFirewallRequest(name = "redis", rules = Some(redisrules))

  val privateNetwork = NetworkCreateRequest(
    name = "Airport Gap Private Network",
    ipRange = "10.0.0.0/16",
    exposeRoutesToVswitch = None,
    labels = None,
    routes = None,
    subnets = None
  )

  val privateNetworkSubnet = NetworkCreateRequestSubnetsInner(
    `type` = NetworkCreateRequestSubnetsInnerEnums.Type.`cloud`,
    networkZone = "us-west",
    ipRange = Some("10.0.1.0/24"),
    vswitchId = None
  )

  val myfirewall = CreateFirewallRequest(
    "my-firewall",
    None,
    Some(
      List(
        Rule(
          direction = RuleEnums.Direction.in,
          protocol = RuleEnums.Protocol.icmp,
          description = Some("Allow icmp traffic"),
          sourceIps = Some(Seq("0.0.0.0/0", "::/0")),
          destinationIps = None,
          port = None
        ),
        Rule(
          direction = RuleEnums.Direction.in,
          protocol = RuleEnums.Protocol.tcp,
          description = Some("Allow http traffic"),
          sourceIps = Some(Seq("0.0.0.0/0", "::/0")),
          destinationIps = None,
          port = Some("80-85")
        )
      )
    )
  )

  val server = CreateServerRequest(
    image = "debian-12",
    name = "node1",
    serverType = "cx23",
    automount = None,
    firewalls = Some(List(CreateServerRequestFirewallsInner(12))),
    labels = None,
    location = None,
    networks = None,
    placementGroup = None,
    publicNet = None,
    sshKeys = None,
    startAfterCreate = None,
    userData = None,
    volumes = Some(List(1234))
  )

  val attachLoadBalancerToNetworkRequest = AttachLoadBalancerToNetworkRequest(
    network = 1234,
    ip = Some("192.168.8.90"),
    ipRange = Some("192.168.8.0/24")
  )

  val attachServerToNetworkRequest = AttachToNetworkRequest(
    network = 1234,
    aliasIps = Some(Seq("10.8.6.7/24")),
    ip = Some("192.168.4.7"),
    ipRange = Some("192.168.4.0/24")
  )

  val certificate = Certificate(
    certificate = Some(
      "-----BEGIN CERTIFICATE-----\nMIIDdzCCAl+gAwIBAgIEUz5b6DANBgkqhkiG9w0BAQsFADBoMQswCQYDVQQGEwJV\nUzELMAkGA1UECAwCTkMxEDAOBgNVBAcMB0R1cmhhbTEMMAoGA1UECgwDSGV0ejEM\nMAoGA1UECwwDSGV0ejEUMBIGA1UEAwwLKi5oZXR6bmVyLmNvbTAeFw0yMTA1MTkx\nNzI0MDBaFw0yMjA1MTkxNzI0MDBaMGgxCzAJBgNVBAYTAlVTMQswCQYDVQQIDAJO\nQzEQMA4GA1UEBwwHRHVyaGFtMQwwCgYDVQQKDANIZXR6MQwwCgYDVQQLDANIZXR6\nMRQwEgYDVQQDDAsqLmhldHpuZXIuY29tMIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8A\nMIIBCgKCAQEAzV6j6u8G7b3p6k9i2n5k3Z2K1rOqvXh5j3Z2K1rOqvXh5j3Z2K1rO\n"
    ),
    created = OffsetDateTime.parse("2021-05-19T17:24:00+00:00"),
    domainNames = Seq("example.com", "www.example.com"),
    fingerprint = Some("AB:CD:EF:12:34:56:78:90:AB:CD:EF:12:34:56:78:90:AB:CD:EF:12:34:56:78:90"),
    id = 123456,
    labels = Map("env" -> "production", "team" -> "devops"),
    name = "example-certificate",
    notValidAfter = Some(OffsetDateTime.parse("2023-05-19T17:24:00+00:00")),
    notValidBefore = Some(OffsetDateTime.parse("2021-05-19T17:24:00+00:00")),
    usedBy = Seq(),
    status = None,
    `type` = Some(CertificateEnums.Type.`uploaded`)
  )

  val createCertificateRequest = CreateCertificateRequest(
    name = "example-certificate",
    certificate = Some(
      "-----BEGIN CERTIFICATE-----\nMIIDdzCCAl+gAwIBAgIEUz5b6DANBgkqhkiG9w0BAQsFADBoMQswCQYDVQQGEwJV\nUzELMAkGA1UECAwCTkMxEDAOBgNVBAcMB0R1cmhhbTEMMAoGA1UECgwDSGV0ejEM\nMAoGA1UECwwDSGV0ejEUMBIGA1UEAwwLKi5oZXR6bmVyLmNvbTAeFw0yMTA1MTkx\nNzI0MDBaFw0yMjA1MTkxNzI0MDBaMGgxCzAJBgNVBAYTAlVTMQswCQYDVQQIDAJO\nQzEQMA4GA1UEBwwHRHVyaGFtMQwwCgYDVQQKDANIZXR6MQwwCgYDVQQLDANIZXR6\nMRQwEgYDVQQDDAsqLmhldHpuZXIuY29tMIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8A\nMIIBCgKCAQEAzV6j6u8G7b3p6k9i2n5k3Z2K1rOqvXh5j3Z2K1rOqvXh5j3Z2K1rO\n"
    ),
    domainNames = Some(Seq("example.com", "www.example.com")),
    labels = Some(Map("env" -> "production", "team" -> "devops")),
    privateKey = Some(
      "-----BEGIN PRIVATE KEY-----\nMIIEvAIBADANBgkqhkiG9w0BAQEFAASCBKYwggSiAgEAAoIBAQDNXqPq7wbtvenq\nT2Lafxk3Z2K1rOqvXh5j3Z2K1rOqvXh5j3Z2K1rOqvXh5j3"
    ),
    `type` = Some(CreateCertificateRequestEnums.Type.`uploaded`)
  )

  val createFirewall = CreateFirewallRequest(
    name = "my-firewall",
    applyTo = None,
    labels = None,
    rules = Some(
      List(
        Rule(
          direction = RuleEnums.Direction.in,
          protocol = RuleEnums.Protocol.icmp,
          description = Some("Allow icmp traffic"),
          sourceIps = Some(Seq("0.0.0.0/0", "::/0")),
          destinationIps = None,
          port = None
        ),
        Rule(
          direction = RuleEnums.Direction.in,
          protocol = RuleEnums.Protocol.tcp,
          description = Some("Allow http traffic"),
          sourceIps = Some(Seq("0.0.0.0/0", "::/0")),
          destinationIps = None,
          port = Some("80-85")
        )
      )
    )
  )

  val createFloatingIpRequest = FloatingIPCreateRequest(
    `type` = FloatingIPCreateRequestEnums.Type.ipv4,
    description = Some("My Floating IP"),
    homeLocation = None,
    labels = Some(Map("env" -> "production")),
    name = Some("my-floating-ip"),
    server = Some(123456)
  )

  val createImageFromServerRequest = CreateImageRequest(
    description = Some("My server image"),
    labels = Some(Map("env" -> "production", "team" -> "devops")),
    `type` = Some(CreateImageRequestEnums.Type.`snapshot`)
  )

  val loadBalancerAlgorithm = LoadBalancerAlgorithm(
    `type` = LoadBalancerAlgorithmEnums.Type.`round_robin`
  )

  val loadBalancerAlgorithm2 = LoadBalancerAlgorithm(
    `type` = LoadBalancerAlgorithmEnums.Type.`least_connections`
  )

  val loadBalancerServiceHealthCheckHttp = LoadBalancerServiceHealthCheckHttp(
    domain = Some("example.com"),
    path = "/healthz",
    response = Some("OK"),
    statusCodes = Some(Seq("200", "201", "202")),
    tls = Some(false)
  )

  val loadBalancerHealthCheck = LoadBalancerServiceHealthCheck(
    interval = 10,
    port = 80,
    protocol = LoadBalancerServiceHealthCheckEnums.Protocol.http,
    retries = 3,
    timeout = 5,
    http = Some(loadBalancerServiceHealthCheckHttp)
  )
  val loadBalancerService = LoadBalancerServiceHTTPSProtocol(
    destinationPort = 80,
    healthCheck = loadBalancerHealthCheck,
    listenPort = 80,
    protocol = LoadBalancerServiceHTTPSProtocolEnums.Protocol.https,
    proxyprotocol = false,
    http = LoadBalancerServiceHTTPSConfig(
      cookieName = "MYSESSIONID",
      cookieLifetime = 300,
      timeoutIdle = 60,
      certificates = Seq(123456, 789012),
      redirectHttp = true,
      stickySessions = true
    )
  )

  val loadBalancerTargetIp = LoadBalancerTargetIP(
    ip = "192.168.0.1"
  )
  val resourceId = LoadBalancerTargetServer(id = 123456, ip = "10.0.1.1")

  val selector = LoadBalancerTargetLabelSelector(
    selector = "env=production"
  )

  val loadBalancerAddTarget = CreateLoadBalancerRequestTargetsInner(
    `type` = CreateLoadBalancerRequestTargetsInnerEnums.Type.`ip`,
    ip = Some(LoadBalancerTargetIP(loadBalancerTargetIp.ip)),
    labelSelector = None,
    server = Some(LoadBalancerTargetServer1(resourceId.id)),
    usePrivateIp = Some(false)
  )

  val createLoadBalancerRequest = CreateLoadBalancerRequest(
    loadBalancerType = "lb11",
    name = "my-load-balancer",
    algorithm = Some(loadBalancerAlgorithm),
    labels = Some(Map("env" -> "production")),
    location = Some("fsn1"),
    network = None,
    networkZone = None,
    publicInterface = Some(true),
    services = Some(Seq(loadBalancerService)),
    targets = Some(
      Seq(
        loadBalancerAddTarget
      )
    )
  )

  val createLoadBalancerRequest2 = CreateLoadBalancerRequest(
    loadBalancerType = "lb21",
    name = "my-load-balancer",
    algorithm = Some(loadBalancerAlgorithm),
    labels = Some(Map("env" -> "production")),
    location = Some("hel1"),
    network = None,
    networkZone = None,
    publicInterface = Some(true),
    services = Some(Seq(loadBalancerService)),
    targets = Some(
      Seq(
        loadBalancerAddTarget
      )
    )
  )

  val createLoadBalancerRequest3 = CreateLoadBalancerRequest(
    loadBalancerType = "lb31",
    name = "my-load-balancer",
    algorithm = Some(loadBalancerAlgorithm),
    labels = Some(Map("env" -> "production")),
    location = Some("nbg1"),
    network = None,
    networkZone = None,
    publicInterface = Some(true),
    services = Some(Seq(loadBalancerService)),
    targets = Some(
      Seq(
        loadBalancerAddTarget
      )
    )
  )
  val loadBalancerPrivateNet =
    ListLoadBalancers200ResponseLoadBalancersInnerPrivateNetInner(
      ip = "192.168.0.1",
      network = 123456L
    )

  val loadBalancerPublicNet =
    ListLoadBalancers200ResponseLoadBalancersInnerPublicNet(
      enabled = true,
      ipv4 = ListLoadBalancers200ResponseLoadBalancersInnerPublicNetIpv4(
        id = Some(1),
        ip = Some("192.168.2.8"),
        blocked = false,
        dnsPtr = Some("")
      ),
      ipv6 = ListLoadBalancers200ResponseLoadBalancersInnerPublicNetIpv6(
        id = Some(2),
        ip = Some("2001:db8::1"),
        blocked = false,
        dnsPtr = Some("")
      )
    )

  val pricePerTime =
    ListLoadBalancerTypes200ResponseLoadBalancerTypesInnerPricesInner(
      includedTraffic = 107374182,
      location = "fsn1",
      priceHourly = ListLoadBalancerTypes200ResponseLoadBalancerTypesInnerPricesInnerPriceHourly(
        net = BigDecimal(0.012),
        gross = BigDecimal(0.01428)
      ),
      priceMonthly = ListLoadBalancerTypes200ResponseLoadBalancerTypesInnerPricesInnerPriceMonthly(
        net = BigDecimal(8.0),
        gross = BigDecimal(9.52)
      ),
      pricePerTbTraffic = ListLoadBalancerTypes200ResponseLoadBalancerTypesInnerPricesInnerPricePerTbTraffic(
        net = BigDecimal(1.0),
        gross = BigDecimal(1.19)
      )
    )

  val loadBalancerType = ListLoadBalancerTypes200ResponseLoadBalancerTypesInner(
    deprecation = Some(
      DeprecationInfo(
        unavailableAfter = OffsetDateTime.parse("2023-12-31T23:59:59+00:00"),
        announced = OffsetDateTime.parse("2023-06-30T23:59:59+00:00")
      )
    ),
    description = "Basic Load Balancer",
    id = 1,
    maxAssignedCertificates = 5,
    maxConnections = 100000,
    maxServices = 10,
    maxTargets = 50,
    name = "lb11",
    prices = Seq(
      pricePerTime
    )
  )

  val sshKey = ListSshKeys200ResponseSshKeysInner(
    created = OffsetDateTime.parse("2021-05-19T17:24:00+00:00"),
    fingerprint = "AB:CD:EF:12:34:56:78:90:AB:CD:EF:12:34:56:78:90:AB:CD:EF:12:34:56:78:90",
    id = 123456,
    labels = Map("env" -> "production", "team" -> "devops"),
    name = "example-ssh-key",
    publicKey = "ssh-rsa AAAAB3NzaC1yc2EAAAADAQABAAABAQCz..."
  )
  val authoritativeNameservers = PrimaryZoneAllOfAuthoritativeNameservers(
    assigned = Seq("ns1.hetzner.com", "ns2.hetzner.com", "ns3.hetzner.com"),
    delegated = Seq("ns1.hetzner.com", "ns2.hetzner.com", "ns3.hetzner.com"),
    delegationLastCheck = Some(OffsetDateTime.parse("2024-06-01T12:00:00+00:00")),
    delegationStatus = Some(
      PrimaryZoneAllOfAuthoritativeNameserversEnums.DelegationStatus.`valid`
    )
  )

  val zone = PrimaryZone(
    authoritativeNameservers = authoritativeNameservers,
    created = OffsetDateTime.parse("2024-06-01T12:00:00+00:00"),
    id = 123456,
    labels = Map("env" -> "production", "team" -> "devops"),
    mode = PrimaryZoneEnums.Mode.primary,
    name = "example.com",
    protection = ListFloatingIps200ResponseFloatingIpsInnerProtection(delete = false),
    recordCount = 42,
    registrar = PrimaryZoneEnums.Registrar.`hetzner`,
    status = PrimaryZoneEnums.Status.`ok`,
    ttl = 3600,
    primaryNameservers = None
  )

  val createCertificateRequest2 = CreateServerRequest(
    image = "debian-12",
    name = "node1",
    serverType = "cx23",
    automount = None,
    firewalls = Some(List(CreateServerRequestFirewallsInner(12))),
    labels = None,
    location = None,
    networks = None,
    placementGroup = None,
    publicNet = None,
    sshKeys = None,
    startAfterCreate = None,
    userData = None,
    volumes = Some(List(1234))
  )

  val createServerRequest3 = CreateServerRequest(
    image = "ubuntu-24.04",
    name = "my-server",
    serverType = "cpx22",
    automount = Some(false),
    firewalls = Some(List(CreateServerRequestFirewallsInner(38))),
    labels = Some(
      Map(
        "environment" -> "prod",
        "example.com/my" -> "label",
        "just-a-key" -> ""
      )
    ),
    location = Some("nbg1"),
    networks = Some(List(456)),
    placementGroup = Some(1),
    publicNet = Some(
      CreateServerRequestPublicNet(
        enableIpv4 = Some(false),
        enableIpv6 = Some(false),
        ipv4 = None,
        ipv6 = None
      )
    ),
    sshKeys = Some(List("my-ssh-key")),
    startAfterCreate = Some(true),
    userData = Some("#cloud-config\nruncmd:\n- [touch, /root/cloud-init-worked]\n"),
    volumes = Some(List(123))
  )

  // LoadBalancerTarget is a union with one class per target `type`, so each
  // target only has the fields that apply to it.
  val loadBalancerTarget = LoadBalancerTargetTypeServer(
    `type` = LoadBalancerTargetTypeServerEnums.Type.`server`,
    healthStatus = Seq(
      LoadBalancerTargetHealthStatusInner(
        listenPort = 80,
        status = LoadBalancerTargetHealthStatusInnerEnums.Status.`healthy`
      )
    ),
    server = LoadBalancerTargetServer(id = 123456, ip = "10.0.1.1"),
    usePrivateIp = true
  )

  val loadBalancerTarget2 = LoadBalancerTargetTypeLabelSelector(
    `type` = LoadBalancerTargetTypeLabelSelectorEnums.Type.`label_selector`,
    labelSelector = LoadBalancerTargetLabelSelector("env=production"),
    targets = Seq(
      LoadBalancerTargetTarget(
        healthStatus = Seq(
          LoadBalancerTargetHealthStatusInner(
            listenPort = 80,
            status = LoadBalancerTargetHealthStatusInnerEnums.Status.`healthy`
          )
        ),
        server = LoadBalancerTargetServer(id = 234567, ip = "10.0.1.2"),
        `type` = "server",
        usePrivateIp = false
      ),
      LoadBalancerTargetTarget(
        healthStatus = Seq(
          LoadBalancerTargetHealthStatusInner(
            listenPort = 80,
            status = LoadBalancerTargetHealthStatusInnerEnums.Status.`unhealthy`
          )
        ),
        server = LoadBalancerTargetServer(id = 345678, ip = "10.0.1.3"),
        `type` = "server",
        usePrivateIp = true
      )
    ),
    usePrivateIp = false
  )

  val loadBalancerTarget3 = LoadBalancerTargetTypeIP(
    `type` = LoadBalancerTargetTypeIPEnums.Type.`ip`,
    healthStatus = Seq(
      LoadBalancerTargetHealthStatusInner(
        listenPort = 80,
        status = LoadBalancerTargetHealthStatusInnerEnums.Status.`healthy`
      )
    ),
    ip = LoadBalancerTargetIP("203.0.113.1")
  )

  val cp = LoadBalancerTargetTypeLabelSelector(
    `type` = LoadBalancerTargetTypeLabelSelectorEnums.Type.`label_selector`,
    labelSelector = LoadBalancerTargetLabelSelector("vm-type=cp"),
    targets = Seq.empty,
    usePrivateIp = true
  )

  val k8sLoadBalancer = CreateLoadBalancerRequest(
    loadBalancerType = "lb11",
    name = "k8s-lb-" + scala.util.Random.alphanumeric.take(8).mkString,
    algorithm = Some(
      LoadBalancerAlgorithm(LoadBalancerAlgorithmEnums.Type.`round_robin`)
    ),
    location = Some("fsn1"),
    publicInterface = Some(true)
  )

  val healthCheck = LoadBalancerServiceHealthCheck(
    interval = 10,
    port = 6443,
    protocol = LoadBalancerServiceHealthCheckEnums.Protocol.tcp,
    retries = 3,
    timeout = 5,
    http = None
  )

  val healthCheck2 = LoadBalancerServiceHealthCheck(
    interval = 10,
    port = 80,
    protocol = LoadBalancerServiceHealthCheckEnums.Protocol.http,
    retries = 3,
    timeout = 5,
    http = None
  )
  val apiService = LoadBalancerServiceHTTPSProtocol(
    protocol = LoadBalancerServiceHTTPSProtocolEnums.Protocol.https,
    listenPort = 6443,
    destinationPort = 6443,
    healthCheck = healthCheck,
    proxyprotocol = false,
    http = LoadBalancerServiceHTTPSConfig(
      cookieName = "",
      cookieLifetime = 0,
      timeoutIdle = 60,
      certificates = Seq.empty,
      redirectHttp = false,
      stickySessions = false
    )
  )
  val httpService = LoadBalancerServiceHTTPSProtocol(
    protocol = LoadBalancerServiceHTTPSProtocolEnums.Protocol.https,
    listenPort = 80,
    destinationPort = 30080,
    healthCheck = healthCheck2,
    proxyprotocol = false,
    http = LoadBalancerServiceHTTPSConfig(
      cookieName = "",
      cookieLifetime = 0,
      timeoutIdle = 60,
      certificates = Seq.empty,
      redirectHttp = false,
      stickySessions = false
    )
  )
  val httpsService = LoadBalancerServiceHTTPSProtocol(
    protocol = LoadBalancerServiceHTTPSProtocolEnums.Protocol.https,
    listenPort = 443,
    destinationPort = 30443,
    healthCheck = healthCheck2,
    proxyprotocol = false,
    http = LoadBalancerServiceHTTPSConfig(
      cookieName = "",
      cookieLifetime = 0,
      timeoutIdle = 60,
      certificates = Seq.empty,
      redirectHttp = false,
      stickySessions = false
    )
  )

  val labelSelectorTarget = CreateLoadBalancerRequestTargetsInner(
    `type` = CreateLoadBalancerRequestTargetsInnerEnums.Type.`label_selector`,
    labelSelector = Some(LoadBalancerTargetLabelSelector("vm-type=cp")),
    usePrivateIp = Some(true)
  )

  val k8sLoadBalancerRequest = CreateLoadBalancerRequest(
    loadBalancerType = "lb11",
    name = "k8s-lb-" + scala.util.Random.alphanumeric.take(8).mkString,
    algorithm = Some(
      LoadBalancerAlgorithm(LoadBalancerAlgorithmEnums.Type.`round_robin`)
    ),
    location = Some("fsn1"),
    publicInterface = Some(true),
    services = Some(Seq(apiService, httpService, httpsService)),
    targets = Some(Seq(labelSelectorTarget))
  )

//Create Private network
//All our servers will be connected to this private network, and external access to internal resources will only be possible through VPN or Load Balancers.
  val createPrivateNetworkRequest = NetworkCreateRequest(
    name = "k8s-private-network",
    ipRange = "10.10.0.0/16",
    exposeRoutesToVswitch = Some(true),
    labels = Some(Map("environment" -> "production", "project" -> "k8s")),
    routes = Some(
      List(
        ListNetworks200ResponseNetworksInnerRoutesInner(
          destination = "10.10.3.0/24",
          gateway = "10.10.3.1"
        ),
        ListNetworks200ResponseNetworksInnerRoutesInner(
          destination = "10.10.4.0/24",
          gateway = "10.10.4.1"
        )
      )
    ),
    subnets = Some(
      List(
        NetworkCreateRequestSubnetsInner(
          `type` = NetworkCreateRequestSubnetsInnerEnums.Type.`cloud`,
          networkZone = "fsn1",
          ipRange = Some("10.10.3.0/24"),
          vswitchId = None
        )
      )
    )
  )

  val createVpnServerRequest = CreateServerRequest(
    image = "ubuntu-24.04",
    name = "vpn-server",
    serverType = "cpx11",
    automount = Some(true),
    firewalls = None,
    labels = Some(
      Map(
        "environment" -> "production",
        "role" -> "vpn-server"
      )
    ),
    location = Some("fsn1"),
    networks = Some(List( /* ID of the private network created earlier */ 123456)),
    placementGroup = None,
    publicNet = Some(
      CreateServerRequestPublicNet(
        enableIpv4 = Some(true),
        enableIpv6 = Some(false),
        ipv4 = None,
        ipv6 = None
      )
    ),
    sshKeys = Some(List("my-ssh-key")),
    startAfterCreate = Some(true),
    userData = Some(
      "#cloud-config\nruncmd:\n- [apt-get, update]\n- [apt-get, install, -y, openvpn]\n"
    ),
    volumes = None
  )

  // We need two Load Balancers: Public Load Balancer distributes incoming traffic from external sources across internal services, Internal Load Balancer will be entry point for private services.

  val createPublicLoadBalancerRequest = CreateLoadBalancerRequest(
    loadBalancerType = "lb11",
    name = "public-load-balancer",
    algorithm = Some(
      LoadBalancerAlgorithm(LoadBalancerAlgorithmEnums.Type.`round_robin`)
    ),
    labels = Some(Map("environment" -> "production", "role" -> "public-lb")),
    location = Some("fsn1"),
    network = Some( /* ID of the private network created earlier */ 123456),
    networkZone = None,
    publicInterface = Some(true),
    services = Some(
      Seq(
        LoadBalancerServiceHTTPSProtocol(
          destinationPort = 80,
          healthCheck = LoadBalancerServiceHealthCheck(
            interval = 10,
            port = 80,
            protocol = LoadBalancerServiceHealthCheckEnums.Protocol.http,
            retries = 3,
            timeout = 5,
            http = Some(
              LoadBalancerServiceHealthCheckHttp(
                domain = Some("example.com"),
                path = "/healthz",
                response = Some("OK"),
                statusCodes = Some(Seq("200")),
                tls = Some(false)
              )
            )
          ),
          listenPort = 80,
          protocol = LoadBalancerServiceHTTPSProtocolEnums.Protocol.https,
          proxyprotocol = false,
          http = LoadBalancerServiceHTTPSConfig(
            cookieName = "",
            cookieLifetime = 0,
            timeoutIdle = 60,
            certificates = Seq.empty,
            redirectHttp = true,
            stickySessions = false
          )
        )
      )
    )
  )

  val createInternalLoadBalancerRequest = CreateLoadBalancerRequest(
    loadBalancerType = "lb11",
    name = "internal-load-balancer",
    algorithm = Some(
      LoadBalancerAlgorithm(LoadBalancerAlgorithmEnums.Type.`least_connections`)
    ),
    labels = Some(Map("environment" -> "production", "role" -> "internal-lb")),
    location = Some("fsn1"),
    network = Some( /* ID of the private network created earlier */ 123456),
    networkZone = None,
    publicInterface = Some(false),
    services = Some(
      Seq(
        LoadBalancerServiceHTTPSProtocol(
          destinationPort = 5432,
          healthCheck = LoadBalancerServiceHealthCheck(
            interval = 10,
            port = 5432,
            protocol = LoadBalancerServiceHealthCheckEnums.Protocol.tcp,
            retries = 3,
            timeout = 5,
            http = None
          ),
          listenPort = 5432,
          protocol = LoadBalancerServiceHTTPSProtocolEnums.Protocol.https,
          proxyprotocol = false,
          http = LoadBalancerServiceHTTPSConfig(
            cookieName = "",
            cookieLifetime = 0,
            timeoutIdle = 60,
            certificates = Seq.empty,
            redirectHttp = false,
            stickySessions = false
          )
        )
      )
    )
  )

//Hetzner Cloud CPX41 server with 8 vCPUs, 16GB RAM and 240GB NVMe SSD is a good option for main Kubernetes node. Select the same location, Ubuntu 24.04, Shared CPX41 instance

  val createK8sMasterNodeRequest = CreateServerRequest(
    image = "ubuntu-24.04",
    name = "k8s-master-node",
    serverType = "cpx41",
    automount = Some(true),
    firewalls = None,
    labels = Some(
      Map(
        "environment" -> "production",
        "role" -> "k8s-master"
      )
    ),
    location = Some("fsn1"),
    networks = Some(List( /* ID of the private network created earlier */ 123456)),
    placementGroup = None,
    publicNet = Some(
      CreateServerRequestPublicNet(
        enableIpv4 = Some(false),
        enableIpv6 = Some(false),
        ipv4 = None,
        ipv6 = None
      )
    ),
    sshKeys = Some(List("my-ssh-key")),
    startAfterCreate = Some(true),
    userData = Some(
      "#cloud-config\nruncmd:\n- [apt-get, update]\n- [apt-get, install, -y, docker.io]\n"
    ),
    volumes = None
  )

  val mywebsite = CreateServerRequest(
    image = "ubuntu-22.04",
    name = "my-personal-website",
    serverType = "cx21",
    automount = Some(true),
    firewalls = Some(
      List(
        CreateServerRequestFirewallsInner(
          /* ID of the website firewall created earlier */ 123456
        )
      )
    ),
    labels = None,
    location = Some("nbg1"),
    networks = None,
    placementGroup = None,
    publicNet = Some(
      CreateServerRequestPublicNet(
        enableIpv4 = Some(true),
        enableIpv6 = Some(false),
        ipv4 = None,
        ipv6 = None
      )
    ),
    sshKeys = Some(List("my-ssh-key")),
    startAfterCreate = Some(true),
    userData = Some(
      "#cloud-config\nruncmd:\n- [apt-get, update]\n- [apt-get, install, -y, nginx]\n"
    ),
    volumes = None
  )

  val mywebsitefirewall = CreateFirewallRequest(
    name = "website-firewall",
    applyTo = None,
    labels = None,
    rules = Some(
      List(
        Rule(
          direction = RuleEnums.Direction.in,
          protocol = RuleEnums.Protocol.tcp,
          description = Some("Allow ssh traffic"),
          destinationIps = None,
          port = Some("22"),
          sourceIps = Some(List("0.0.0.0/0", "::/0"))
        ),
        Rule(
          direction = RuleEnums.Direction.in,
          protocol = RuleEnums.Protocol.tcp,
          description = Some("Allow http traffic"),
          destinationIps = None,
          port = Some("80"),
          sourceIps = Some(List("0.0.0.0/0", "::/0"))
        ),
        Rule(
          direction = RuleEnums.Direction.in,
          protocol = RuleEnums.Protocol.tcp,
          description = Some("Allow https traffic"),
          destinationIps = None,
          port = Some("443"),
          sourceIps = Some(List("0.0.0.0/0", "::/0"))
        )
      )
    )
  )

  val mywebsitelb = CreateLoadBalancerRequest(
    loadBalancerType = "lb11",
    name = "website-lb",
    algorithm = Some(
      LoadBalancerAlgorithm(LoadBalancerAlgorithmEnums.Type.`round_robin`)
    ),
    labels = None,
    location = Some("nbg1"),
    network = None,
    networkZone = None,
    publicInterface = Some(true),
    services = Some(
      Seq(
        LoadBalancerServiceHTTPSProtocol(
          destinationPort = 80,
          healthCheck = LoadBalancerServiceHealthCheck(
            interval = 10,
            port = 80,
            protocol = LoadBalancerServiceHealthCheckEnums.Protocol.http,
            retries = 3,
            timeout = 5,
            http = Some(
              LoadBalancerServiceHealthCheckHttp(
                domain = Some("my-personal-website.com"),
                path = "/",
                response = Some(""),
                statusCodes = Some(Seq("200")),
                tls = Some(false)
              )
            )
          ),
          listenPort = 80,
          protocol = LoadBalancerServiceHTTPSProtocolEnums.Protocol.https,
          proxyprotocol = false,
          http = LoadBalancerServiceHTTPSConfig(
            cookieName = "",
            cookieLifetime = 0,
            timeoutIdle = 60,
            certificates = Seq.empty,
            redirectHttp = true,
            stickySessions = false
          )
        )
      )
    )
  )

  val mywebsitelbtarget = CreateLoadBalancerRequestTargetsInner(
    `type` = CreateLoadBalancerRequestTargetsInnerEnums.Type.`server`,
    ip = None,
    labelSelector = None,
    server = Some(
      LoadBalancerTargetServer1(
        /* ID of the website server created earlier */ 123456
      )
    ),
    usePrivateIp = Some(false)
  )

  val mywebsitelbrequest = CreateLoadBalancerRequest(
    loadBalancerType = "lb11",
    name = "website-lb",
    algorithm = Some(
      LoadBalancerAlgorithm(LoadBalancerAlgorithmEnums.Type.`round_robin`)
    ),
    labels = None,
    location = Some("nbg1"),
    network = None,
    networkZone = None,
    publicInterface = Some(true),
    services = Some(
      Seq(
        LoadBalancerServiceHTTPSProtocol(
          destinationPort = 80,
          healthCheck = LoadBalancerServiceHealthCheck(
            interval = 10,
            port = 80,
            protocol = LoadBalancerServiceHealthCheckEnums.Protocol.http,
            retries = 3,
            timeout = 5,
            http = Some(
              LoadBalancerServiceHealthCheckHttp(
                domain = Some("my-personal-website.com"),
                path = "/",
                response = Some(""),
                statusCodes = Some(Seq("200")),
                tls = Some(false)
              )
            )
          ),
          listenPort = 80,
          protocol = LoadBalancerServiceHTTPSProtocolEnums.Protocol.https,
          proxyprotocol = false,
          http = LoadBalancerServiceHTTPSConfig(
            cookieName = "",
            cookieLifetime = 0,
            timeoutIdle = 60,
            certificates = Seq.empty,
            redirectHttp = true,
            stickySessions = false
          )
        )
      )
    ),
    targets = Some(
      Seq(
        mywebsitelbtarget
      )
    )
  )

  val createSshKeyRequest = CreateSshKeyRequest(
    name = "example-ssh-key",
    publicKey = "ssh-rsa AAAAB3NzaC1yc2EAAAADAQABAAABAQCz...",
    labels = Some(Map("env" -> "production", "team" -> "devops"))
  )

  val cx23ServerRequest = CreateServerRequest(
    image = "ubuntu-24.04",
    name = "cx23-server",
    serverType = "cx23",
    automount = Some(true),
    firewalls = None,
    labels = Some(
      Map(
        "environment" -> "production",
        "role" -> "web-server"
      )
    ),
    location = Some("fsn1"),
    networks = None,
    placementGroup = None,
    publicNet = Some(
      CreateServerRequestPublicNet(
        enableIpv4 = Some(true),
        enableIpv6 = Some(false),
        ipv4 = None,
        ipv6 = None
      )
    ),
    sshKeys = Some(List("my-ssh-key")),
    startAfterCreate = Some(true),
    userData = Some(
      "#cloud-config\nruncmd:\n- [apt-get, update]\n- [apt-get, install, -y, nginx]\n"
    ),
    volumes = None
  )

  val cax11ServerRequest = CreateServerRequest(
    image = "ubuntu-24.04",
    name = "cax11-server",
    serverType = "cax11",
    automount = Some(true),
    firewalls = None,
    labels = Some(
      Map(
        "environment" -> "production",
        "role" -> "web-server"
      )
    ),
    location = Some("fsn1"),
    networks = None,
    placementGroup = None,
    publicNet = Some(
      CreateServerRequestPublicNet(
        enableIpv4 = Some(true),
        enableIpv6 = Some(false),
        ipv4 = None,
        ipv6 = None
      )
    ),
    sshKeys = Some(List("my-ssh-key")),
    startAfterCreate = Some(true),
    userData = Some(
      "#cloud-config\nruncmd:\n- [apt-get, update]\n- [apt-get, install, -y, nginx]\n"
    ),
    volumes = None
  )

  val cx33ServerRequest = CreateServerRequest(
    image = "ubuntu-24.04",
    name = "cx33-server",
    serverType = "cx33",
    automount = Some(true),
    firewalls = None,
    labels = Some(
      Map(
        "environment" -> "production",
        "role" -> "web-server"
      )
    ),
    location = Some("fsn1"),
    networks = None,
    placementGroup = None,
    publicNet = Some(
      CreateServerRequestPublicNet(
        enableIpv4 = Some(true),
        enableIpv6 = Some(false),
        ipv4 = None,
        ipv6 = None
      )
    ),
    sshKeys = Some(List("my-ssh-key")),
    startAfterCreate = Some(true),
    userData = Some(
      "#cloud-config\nruncmd:\n- [apt-get, update]\n- [apt-get, install, -y, nginx]\n"
    ),
    volumes = None
  )

  val cax21ServerRequest = CreateServerRequest(
    image = "ubuntu-24.04",
    name = "cax21-server",
    serverType = "cax21",
    automount = Some(true),
    firewalls = None,
    labels = Some(
      Map(
        "environment" -> "production",
        "role" -> "web-server"
      )
    ),
    location = Some("fsn1"),
    networks = None,
    placementGroup = None,
    publicNet = Some(
      CreateServerRequestPublicNet(
        enableIpv4 = Some(true),
        enableIpv6 = Some(false),
        ipv4 = None,
        ipv6 = None
      )
    ),
    sshKeys = Some(List("my-ssh-key")),
    startAfterCreate = Some(true),
    userData = Some(
      "#cloud-config\nruncmd:\n- [apt-get, update]\n- [apt-get, install, -y, nginx]\n"
    ),
    volumes = None
  )

  val cx43ServerRequest = CreateServerRequest(
    image = "ubuntu-24.04",
    name = "cx43-server",
    serverType = "cx43",
    automount = Some(true),
    firewalls = None,
    labels = Some(
      Map(
        "environment" -> "production",
        "role" -> "web-server"
      )
    ),
    location = Some("fsn1"),
    networks = None,
    placementGroup = None,
    publicNet = Some(
      CreateServerRequestPublicNet(
        enableIpv4 = Some(true),
        enableIpv6 = Some(false),
        ipv4 = None,
        ipv6 = None
      )
    ),
    sshKeys = Some(List("my-ssh-key")),
    startAfterCreate = Some(true),
    userData = Some(
      "#cloud-config\nruncmd:\n- [apt-get, update]\n- [apt-get, install, -y, nginx]\n"
    ),
    volumes = None
  )

  val cax31ServerRequest = CreateServerRequest(
    image = "ubuntu-24.04",
    name = "cax31-server",
    serverType = "cax31",
    automount = Some(true),
    firewalls = None,
    labels = Some(
      Map(
        "environment" -> "production",
        "role" -> "web-server"
      )
    ),
    location = Some("fsn1"),
    networks = None,
    placementGroup = None,
    publicNet = Some(
      CreateServerRequestPublicNet(
        enableIpv4 = Some(true),
        enableIpv6 = Some(false),
        ipv4 = None,
        ipv6 = None
      )
    ),
    sshKeys = Some(List("my-ssh-key")),
    startAfterCreate = Some(true),
    userData = Some(
      "#cloud-config\nruncmd:\n- [apt-get, update]\n- [apt-get, install, -y, nginx]\n"
    ),
    volumes = None
  )

  val cax41ServerRequest = CreateServerRequest(
    image = "ubuntu-24.04",
    name = "cax41-server",
    serverType = "cax41",
    automount = Some(true),
    firewalls = None,
    labels = Some(
      Map(
        "environment" -> "production",
        "role" -> "web-server"
      )
    ),
    location = Some("fsn1"),
    networks = None,
    placementGroup = None,
    publicNet = Some(
      CreateServerRequestPublicNet(
        enableIpv4 = Some(true),
        enableIpv6 = Some(false),
        ipv4 = None,
        ipv6 = None
      )
    ),
    sshKeys = Some(List("my-ssh-key")),
    startAfterCreate = Some(true),
    userData = Some(
      "#cloud-config\nruncmd:\n- [apt-get, update]\n- [apt-get, install, -y, nginx]\n"
    ),
    volumes = None
  )

  val cx53ServerRequest = CreateServerRequest(
    image = "ubuntu-24.04",
    name = "cx53-server",
    serverType = "cx53",
    automount = Some(true),
    firewalls = None,
    labels = Some(
      Map(
        "environment" -> "production",
        "role" -> "web-server"
      )
    ),
    location = Some("fsn1"),
    networks = None,
    placementGroup = None,
    publicNet = Some(
      CreateServerRequestPublicNet(
        enableIpv4 = Some(true),
        enableIpv6 = Some(false),
        ipv4 = None,
        ipv6 = None
      )
    ),
    sshKeys = Some(List("my-ssh-key")),
    startAfterCreate = Some(true),
    userData = Some(
      "#cloud-config\nruncmd:\n- [apt-get, update]\n- [apt-get, install, -y, nginx]\n"
    ),
    volumes = None
  )

  val keyId = UUID.randomUUID().toString()
//java key pair generation
  val keyPair =
    java.security.KeyPairGenerator.getInstance("RSA").generateKeyPair()
  val publicKeyPEM =
    java.util.Base64.getEncoder.encodeToString(keyPair.getPublic.getEncoded)
  val privateKeyPEM =
    java.util.Base64.getEncoder.encodeToString(keyPair.getPrivate.getEncoded)

  val createSshKeyRequest2 = CreateSshKeyRequest(
    name = s"auto-generated-key-$keyId",
    publicKey = publicKeyPEM,
    labels = Some(Map("env" -> "automation", "key-id" -> keyId))
  )
  val rules = Seq(
    // Allow HTTPS from anywhere
    Rule(
      direction = RuleEnums.Direction.in,
      protocol = RuleEnums.Protocol.tcp,
      port = Some("443"),
      sourceIps = Some(Seq("0.0.0.0/0", "::/0"))
    ),
    // Allow SSH only from a specific Management IP
    Rule(
      direction = RuleEnums.Direction.in,
      protocol = RuleEnums.Protocol.tcp,
      port = Some("22"),
      sourceIps = Some(Seq("1.2.3.4/32"))
    )
  )

  // your Load Balancer should distribute traffic across multiple redundant targets (Servers or IP addresses).

  // Private Networking: Use attachLoadBalancerToNetwork to connect the Load Balancer to a Cloud Network. This allows the Load Balancer to communicate with backend servers via their private IPs.

  val createLoadBalancerWithNetworkRequest = CreateLoadBalancerRequest(
    loadBalancerType = "lb11",
    name = "redundant-lb",
    algorithm = Some(
      LoadBalancerAlgorithm(LoadBalancerAlgorithmEnums.Type.`round_robin`)
    ),
    labels = Some(Map("environment" -> "production", "role" -> "redundant-lb")),
    location = Some("fsn1"),
    network = Some( /* ID of the private network created earlier */ 123456),
    networkZone = None,
    publicInterface = Some(true),
    services = Some(
      Seq(
        LoadBalancerServiceHTTPSProtocol(
          destinationPort = 80,
          healthCheck = LoadBalancerServiceHealthCheck(
            interval = 10,
            port = 80,
            protocol = LoadBalancerServiceHealthCheckEnums.Protocol.http,
            retries = 3,
            timeout = 5,
            http = Some(
              LoadBalancerServiceHealthCheckHttp(
                domain = Some("redundant.example.com"),
                path = "/healthz",
                response = Some("OK"),
                statusCodes = Some(Seq("200")),
                tls = Some(false)
              )
            )
          ),
          listenPort = 80,
          protocol = LoadBalancerServiceHTTPSProtocolEnums.Protocol.https,
          proxyprotocol = false,
          http = LoadBalancerServiceHTTPSConfig(
            cookieName = "",
            cookieLifetime = 0,
            timeoutIdle = 60,
            certificates = Seq.empty,
            redirectHttp = true,
            stickySessions = false
          )
        )
      )
    )
  )

  /// Delete Protection: Immediately after creation, call changeLoadBalancerProtection with delete = true. This prevents the deleteLoadBalancer method from executing unless protection is manually removed first
  val protectLoadBalancerRequest = ChangeLoadBalancerProtectionRequest(
    delete = Some(true)
  )

//// Attach to Private Network

  val attachLoadBalancerToNetworkRequest2 = AttachLoadBalancerToNetworkRequest(
    network = 123456,
    ip = Some("192.168.8.5"),
    ipRange = Some("192.168.0.0/16")
  )

// val changeFloatingIpProtectionRequest = ChangeFloatingIpProtectionRequest(
//     delete = Some(true)
//   )

  val changeImageProtectionRequest = ChangeImageProtectionRequest(
    delete = Some(true)
  )

  val changeLoadBalancerProtectionRequest = ChangeLoadBalancerProtectionRequest(
    delete = Some(true)
  )

  val changeNetworkProtectionRequest = ChangeProtectionRequest(
    delete = Some(true)
  )

  val changeNetworkProtectionRequest2 = ChangeProtectionRequest(
    delete = Some(true)
  )

  // val changePrmaryIpProtectionRequest = ChangePrimaryIpProtectionRequest(
  //   delete = Some(true)
  // )

  val changeProtectionRequest = ChangeProtectionRequest(
    delete = Some(true)
  )

  val changeRrsetsProtectionRequest = ChangeProtectionRequest(
    delete = Some(true)
  )

  val changeServerProtectionRequest = ChangeServerProtectionRequest(
    delete = Some(true),
    rebuild = Some(true)
  )

  val changeVolumeProtectionRequest = ChangeVolumeProtectionRequest(
    delete = Some(true)
  )

  val changeZoneProtectionRequest = ChangeZoneProtectionRequest(
    delete = Some(true)
  )

  val subnet1 = NetworkCreateRequestSubnetsInner(
    networkZone = "fsn1",
    `type` = NetworkCreateRequestSubnetsInnerEnums.Type.`cloud`,
    ipRange = Some("192.168.0.0/24"),
    vswitchId = None
  )

  val subnet2 = NetworkCreateRequestSubnetsInner(
    networkZone = "fsn1",
    `type` = NetworkCreateRequestSubnetsInnerEnums.Type.`vswitch`,
    ipRange = Some("192.168.1.0/24"),
    vswitchId = None
  )

  val subnet3 = NetworkCreateRequestSubnetsInner(
    networkZone = "fsn1",
    `type` = NetworkCreateRequestSubnetsInnerEnums.Type.`cloud`,
    ipRange = Some("192.168.2.0/24"),
    vswitchId = None
  )

  val subnet4 = NetworkCreateRequestSubnetsInner(
    networkZone = "fsn1",
    `type` = NetworkCreateRequestSubnetsInnerEnums.Type.`vswitch`,
    ipRange = Some("192.168.3.0/24"),
    vswitchId = None
  )

  val subnet5 = NetworkCreateRequestSubnetsInner(
    networkZone = "fsn1",
    `type` = NetworkCreateRequestSubnetsInnerEnums.Type.`server`,
    ipRange = Some("192.168.4.0/24"),
    vswitchId = None
  )

  val subnet6 = NetworkCreateRequestSubnetsInner(
    networkZone = "fsn1",
    `type` = NetworkCreateRequestSubnetsInnerEnums.Type.`cloud`,
    ipRange = Some("192.168.5.0/24"),
    vswitchId = None
  )

  val controlPlaneFirewall = CreateFirewallRequest(
    name = "controlplane",
    applyTo = None,
    labels = Some(
      Map(
        "type" -> "infra",
        "label" -> "controlplane"
      )
    ),
    rules = Some(
      List(
        Rule(
          direction = RuleEnums.Direction.in,
          protocol = RuleEnums.Protocol.icmp,
          description = Some("Allow ICMP traffic"),
          destinationIps = None,
          port = None,
          sourceIps = Some(
            List("10.10.0.0/16", "::/0")
          )
        ),
        Rule(
          direction = RuleEnums.Direction.in,
          protocol = RuleEnums.Protocol.udp,
          description = Some("Allow UDP traffic from VPC"),
          destinationIps = None,
          port = Some("any"),
          sourceIps = Some(
            List("10.10.0.0/16")
          )
        ),
        Rule(
          direction = RuleEnums.Direction.in,
          protocol = RuleEnums.Protocol.tcp,
          description = Some("Allow TCP traffic from VPC"),
          destinationIps = None,
          port = Some("any"),
          sourceIps = Some(
            List("10.10.0.0/16")
          )
        ),
        Rule(
          direction = RuleEnums.Direction.in,
          protocol = RuleEnums.Protocol.tcp,
          description = Some("Allow HTTP traffic from admins"),
          destinationIps = None,
          port = Some("80"),
          sourceIps = Some(
            List("0.0.0.0/0")
          )
        ),
        Rule(
          direction = RuleEnums.Direction.in,
          protocol = RuleEnums.Protocol.tcp,
          description = Some("Allow HTTPS traffic from admins"),
          destinationIps = None,
          port = Some("443"),
          sourceIps = Some(
            List("0.0.0.0/0")
          )
        ),
        Rule(
          direction = RuleEnums.Direction.in,
          protocol = RuleEnums.Protocol.tcp,
          description = Some("Allow kube-apiserver traffic"),
          destinationIps = None,
          port = Some("6443"),
          sourceIps = Some(
            List("10.10.0.0/16", "0.0.0.0/0")
          )
        )
      )
    )
  )

  val webFirewall = CreateFirewallRequest(
    name = "web",
    applyTo = None,
    labels = Some(
      Map(
        "type" -> "infra",
        "label" -> "web"
      )
    ),
    rules = Some(
      List(
        Rule(
          direction = RuleEnums.Direction.in,
          protocol = RuleEnums.Protocol.icmp,
          description = Some("Allow ICMP traffic"),
          destinationIps = None,
          port = None,
          sourceIps = Some(
            List("10.10.0.0/16", "::/0")
          )
        ),
        Rule(
          direction = RuleEnums.Direction.in,
          protocol = RuleEnums.Protocol.udp,
          description = Some("Allow UDP traffic from VPC"),
          destinationIps = None,
          port = Some("any"),
          sourceIps = Some(
            List("10.10.0.0/16")
          )
        ),
        Rule(
          direction = RuleEnums.Direction.in,
          protocol = RuleEnums.Protocol.tcp,
          description = Some("Allow TCP traffic from VPC"),
          destinationIps = None,
          port = Some("any"),
          sourceIps = Some(
            List("10.10.0.0/16")
          )
        ),
        Rule(
          direction = RuleEnums.Direction.in,
          protocol = RuleEnums.Protocol.tcp,
          description = Some("Allow HTTP traffic from web whitelist"),
          destinationIps = None,
          port = Some("80"),
          sourceIps = Some(
            List("0.0.0.0/0")
          )
        ),
        Rule(
          direction = RuleEnums.Direction.in,
          protocol = RuleEnums.Protocol.tcp,
          description = Some("Allow HTTPS traffic from web whitelist"),
          destinationIps = None,
          port = Some("443"),
          sourceIps = Some(
            List("0.0.0.0/0")
          )
        ),
        Rule(
          direction = RuleEnums.Direction.in,
          protocol = RuleEnums.Protocol.tcp,
          description = Some("Allow cilium health traffic"),
          destinationIps = None,
          port = Some("4240"),
          sourceIps = Some(
            List("::/0")
          )
        )
      )
    )
  )

  val workerFirewall = CreateFirewallRequest(
    name = "worker",
    applyTo = None,
    labels = Some(
      Map(
        "type" -> "infra",
        "label" -> "worker"
      )
    ),
    rules = Some(
      List(
        Rule(
          direction = RuleEnums.Direction.in,
          protocol = RuleEnums.Protocol.icmp,
          description = Some("Allow ICMP traffic"),
          destinationIps = None,
          port = None,
          sourceIps = Some(
            List("10.10.0.0/16", "::/0")
          )
        ),
        Rule(
          direction = RuleEnums.Direction.in,
          protocol = RuleEnums.Protocol.udp,
          description = Some("Allow UDP traffic from VPC"),
          destinationIps = None,
          port = Some("any"),
          sourceIps = Some(
            List("10.10.0.0/16")
          )
        ),
        Rule(
          direction = RuleEnums.Direction.in,
          protocol = RuleEnums.Protocol.tcp,
          description = Some("Allow TCP traffic from VPC"),
          destinationIps = None,
          port = Some("any"),
          sourceIps = Some(
            List("10.10.0.0/16")
          )
        ),
        Rule(
          direction = RuleEnums.Direction.in,
          protocol = RuleEnums.Protocol.tcp,
          description = Some("Allow cilium health traffic"),
          destinationIps = None,
          port = Some("4240"),
          sourceIps = Some(
            List("::/0")
          )
        )
      )
    )
  )

  val workerAutoScaleFirewall = CreateFirewallRequest(
    name = "worker-auto-scale",
    applyTo = None,
    labels = Some(
      Map(
        "type" -> "infra",
        "label" -> "worker-auto-scale"
      )
    ),
    rules = Some(
      List(
        Rule(
          direction = RuleEnums.Direction.in,
          protocol = RuleEnums.Protocol.icmp,
          description = Some("Allow ICMP traffic"),
          destinationIps = None,
          port = None,
          sourceIps = Some(
            List("10.10.0.0/16", "::/0")
          )
        ),
        Rule(
          direction = RuleEnums.Direction.in,
          protocol = RuleEnums.Protocol.udp,
          description = Some("Allow UDP traffic from VPC"),
          destinationIps = None,
          port = Some("any"),
          sourceIps = Some(
            List("10.10.0.0/16")
          )
        ),
        Rule(
          direction = RuleEnums.Direction.in,
          protocol = RuleEnums.Protocol.tcp,
          description = Some("Allow TCP traffic from VPC"),
          destinationIps = None,
          port = Some("any"),
          sourceIps = Some(
            List("10.10.0.0/16")
          )
        ),
        Rule(
          direction = RuleEnums.Direction.in,
          protocol = RuleEnums.Protocol.tcp,
          description = Some("Allow cilium health traffic"),
          destinationIps = None,
          port = Some("4240"),
          sourceIps = Some(
            List("::/0")
          )
        )
      )
    )
  )

  val mmanagementlbrequest = CreateLoadBalancerRequest(
    loadBalancerType = "lb11",
    name = "management-load-balancer",
    algorithm = Some(
      LoadBalancerAlgorithm(LoadBalancerAlgorithmEnums.Type.`least_connections`)
    ),
    labels = Some(Map("environment" -> "production", "role" -> "management-lb")),
    location = Some("fsn1"),
    network = Some( /* ID of the private network created earlier */ 123456),
    networkZone = None,
    publicInterface = Some(false),
    services = Some(
      Seq(
        LoadBalancerServiceHTTPSProtocol(
          destinationPort = 6443,
          healthCheck = LoadBalancerServiceHealthCheck(
            interval = 10,
            port = 6443,
            protocol = LoadBalancerServiceHealthCheckEnums.Protocol.tcp,
            retries = 3,
            timeout = 5,
            http = None
          ),
          listenPort = 6443,
          protocol = LoadBalancerServiceHTTPSProtocolEnums.Protocol.https,
          proxyprotocol = false,
          http = LoadBalancerServiceHTTPSConfig(
            cookieName = "",
            cookieLifetime = 0,
            timeoutIdle = 60,
            certificates = Seq.empty,
            redirectHttp = false,
            stickySessions = false
          )
        ),
        LoadBalancerServiceHTTPSProtocol(
          destinationPort = 22,
          healthCheck = LoadBalancerServiceHealthCheck(
            interval = 10,
            port = 22,
            protocol = LoadBalancerServiceHealthCheckEnums.Protocol.tcp,
            retries = 3,
            timeout = 5,
            http = None
          ),
          listenPort = 22,
          protocol = LoadBalancerServiceHTTPSProtocolEnums.Protocol.https,
          proxyprotocol = false,
          http = LoadBalancerServiceHTTPSConfig(
            cookieName = "",
            cookieLifetime = 0,
            timeoutIdle = 60,
            certificates = Seq.empty,
            redirectHttp = false,
            stickySessions = false
          )
        )
      )
    )
  )

  val managementlbNetworkRegistration = AttachLoadBalancerToNetworkRequest(
    network = 123456,
    ip = Some("10.20.3.2"),
    ipRange = Some("10.20.3.0/24")
  )

  val managementlbTarget = CreateLoadBalancerRequestTargetsInner(
    `type` = CreateLoadBalancerRequestTargetsInnerEnums.Type.`server`,
    ip = None,
    labelSelector = None,
    server = Some(
      LoadBalancerTargetServer1( /* ID of the management server created earlier */ 123456)
    ),
    usePrivateIp = Some(true)
  )
  val managementlbrequest = CreateLoadBalancerRequest(
    loadBalancerType = "lb11",
    name = "management-load-balancer",
    algorithm = Some(
      LoadBalancerAlgorithm(LoadBalancerAlgorithmEnums.Type.`least_connections`)
    ),
    labels = Some(Map("environment" -> "production", "role" -> "management-lb")),
    location = Some("fsn1"),
    network = Some( /* ID of the private network created earlier */ 123456),
    networkZone = None,
    publicInterface = Some(false),
    services = Some(
      Seq(
        LoadBalancerServiceHTTPSProtocol(
          destinationPort = 6443,
          healthCheck = LoadBalancerServiceHealthCheck(
            interval = 10,
            port = 6443,
            protocol = LoadBalancerServiceHealthCheckEnums.Protocol.tcp,
            retries = 3,
            timeout = 5,
            http = None
          ),
          listenPort = 6443,
          protocol = LoadBalancerServiceHTTPSProtocolEnums.Protocol.https,
          proxyprotocol = false,
          http = LoadBalancerServiceHTTPSConfig(
            cookieName = "",
            cookieLifetime = 0,
            timeoutIdle = 60,
            certificates = Seq.empty,
            redirectHttp = false,
            stickySessions = false
          )
        ),
        LoadBalancerServiceHTTPSProtocol(
          destinationPort = 22,
          healthCheck = LoadBalancerServiceHealthCheck(
            interval = 10,
            port = 22,
            protocol = LoadBalancerServiceHealthCheckEnums.Protocol.tcp,
            retries = 3,
            timeout = 5,
            http = None
          ),
          listenPort = 22,
          protocol = LoadBalancerServiceHTTPSProtocolEnums.Protocol.https,
          proxyprotocol = false,
          http = LoadBalancerServiceHTTPSConfig(
            cookieName = "",
            cookieLifetime = 0,
            timeoutIdle = 60,
            certificates = Seq.empty,
            redirectHttp = false,
            stickySessions = false
          )
        )
      )
    ),
    targets = Some(
      Seq(
        managementlbTarget
      )
    )
  )

  val mywebsiteserver = CreateServerRequest(
    image = "ubuntu-24.04",
    name = "website-server",
    serverType = "cx11",
    automount = Some(true),
    firewalls = Some(List(CreateServerRequestFirewallsInner(123456))),
    labels = Some(
      Map(
        "environment" -> "production",
        "role" -> "website-server"
      )
    ),
    location = Some("nbg1"),
    networks = None,
    placementGroup = None,
    publicNet = Some(
      CreateServerRequestPublicNet(
        enableIpv4 = Some(true),
        enableIpv6 = Some(true),
        ipv4 = None,
        ipv6 = None
      )
    ),
    sshKeys = Some(List("my-ssh-key")),
    startAfterCreate = Some(true),
    userData = Some(
      "#cloud-config\nruncmd:\n- [apt-get, update]\n- [apt-get, install, -y, nginx]\n"
    ),
    volumes = None
  )

  val managementlbk8sservice = LoadBalancerServiceHTTPSProtocol(
    destinationPort = 6443,
    healthCheck = LoadBalancerServiceHealthCheck(
      interval = 10,
      port = 6443,
      protocol = LoadBalancerServiceHealthCheckEnums.Protocol.tcp,
      retries = 3,
      timeout = 5,
      http = None
    ),
    listenPort = 6443,
    protocol = LoadBalancerServiceHTTPSProtocolEnums.Protocol.https,
    proxyprotocol = false,
    http = LoadBalancerServiceHTTPSConfig(
      cookieName = "",
      cookieLifetime = 0,
      timeoutIdle = 60,
      certificates = Seq.empty,
      redirectHttp = false,
      stickySessions = false
    )
  )

  val managementlbsshservice = LoadBalancerServiceHTTPSProtocol(
    destinationPort = 22,
    healthCheck = LoadBalancerServiceHealthCheck(
      interval = 10,
      port = 22,
      protocol = LoadBalancerServiceHealthCheckEnums.Protocol.tcp,
      retries = 3,
      timeout = 5,
      http = None
    ),
    listenPort = 22,
    protocol = LoadBalancerServiceHTTPSProtocolEnums.Protocol.https,
    proxyprotocol = false,
    http = LoadBalancerServiceHTTPSConfig(
      cookieName = "",
      cookieLifetime = 0,
      timeoutIdle = 60,
      certificates = Seq.empty,
      redirectHttp = false,
      stickySessions = false
    )
  )

  val managementlbregisterservice = LoadBalancerServiceHTTPSProtocol(
    destinationPort = 9345,
    healthCheck = LoadBalancerServiceHealthCheck(
      interval = 10,
      port = 9345,
      protocol = LoadBalancerServiceHealthCheckEnums.Protocol.tcp,
      retries = 3,
      timeout = 5,
      http = None
    ),
    listenPort = 9345,
    protocol = LoadBalancerServiceHTTPSProtocolEnums.Protocol.https,
    proxyprotocol = false,
    http = LoadBalancerServiceHTTPSConfig(
      cookieName = "",
      cookieLifetime = 0,
      timeoutIdle = 60,
      certificates = Seq.empty,
      redirectHttp = false,
      stickySessions = false
    )
  )

  val managementlbservice = LoadBalancerServiceHTTPSProtocol(
    destinationPort = 8080,
    healthCheck = LoadBalancerServiceHealthCheck(
      interval = 10,
      port = 8080,
      protocol = LoadBalancerServiceHealthCheckEnums.Protocol.tcp,
      retries = 3,
      timeout = 5,
      http = None
    ),
    listenPort = 8080,
    protocol = LoadBalancerServiceHTTPSProtocolEnums.Protocol.https,
    proxyprotocol = false,
    http = LoadBalancerServiceHTTPSConfig(
      cookieName = "",
      cookieLifetime = 0,
      timeoutIdle = 60,
      certificates = Seq.empty,
      redirectHttp = false,
      stickySessions = false
    )
  )

  val kubernetesInternalNetwork = NetworkCreateRequest(
    name = "kubernetes-internal-network",
    ipRange = "172.16.0.0/12",
    labels = Some(
      Map("automated" -> "true")
    )
  )

  val rancherManagementSshKey = CreateSshKeyRequest(
    name = "rancher-management-key",
    publicKey = "publicKeyPEM",
    labels = Some(
      Map("automated" -> "true")
    )
  )

  val rancherManagementServer = CreateServerRequest(
    image = "ubuntu-20.04",
    name = "rancher-management-node",
    serverType = "cx11",
    automount = Some(true),
    firewalls = None,
    labels = Some(
      Map(
        "environment" -> "production",
        "role" -> "rancher-management-node"
      )
    ),
    location = Some("fsn1"),
    networks = Some(List(78678L)),
    placementGroup = None,
    publicNet = Some(
      CreateServerRequestPublicNet(
        enableIpv4 = Some(true),
        enableIpv6 = Some(true),
        ipv4 = None,
        ipv6 = None
      )
    ),
    sshKeys = Some(List("rancher-management-key")),
    startAfterCreate = Some(true),
    userData = Some(
      """#cloud-config
runcmd:
- [apt-get, update]
- [apt-get, install, -y, docker.io]
- [curl, -fsSL, https://releases.rancher.com/install-docker/20.10.sh, |, sh]
- [docker, run, -d, --restart=unless-stopped, -p, 80:80, -p, 443:443, rancher/rancher]
"""
    ),
    volumes = None
  )

  val cx11ServerRequest = CreateServerRequest(
    image = "ubuntu-24.04",
    name = "cx11-server",
    serverType = "cx11",
    automount = Some(true),
    firewalls = None,
    labels = Some(
      Map(
        "environment" -> "production",
        "role" -> "web-server"
      )
    ),
    location = Some("fsn1"),
    networks = None,
    placementGroup = None,
    publicNet = Some(
      CreateServerRequestPublicNet(
        enableIpv4 = Some(true),
        enableIpv6 = Some(false),
        ipv4 = None,
        ipv6 = None
      )
    ),
    sshKeys = Some(List("my-ssh-key")),
    startAfterCreate = Some(true),
    userData = Some(
      "#cloud-config\nruncmd:\n- [apt-get, update]\n- [apt-get, install, -y, nginx]\n"
    ),
    volumes = None
  )

//This is the actual IP range the servers and Load Balancer will use for their private communication.
  val rancherManagementSubnet = NetworkCreateRequestSubnetsInner(
    networkZone = "fsn1",
    `type` = NetworkCreateRequestSubnetsInnerEnums.Type.`cloud`,
    ipRange = Some("172.16.0.0/24"),
    vswitchId = None
  )
  val rancherManagementSubnet2 = NetworkCreateRequestSubnetsInner(
    networkZone = "fsn1",
    `type` = NetworkCreateRequestSubnetsInnerEnums.Type.cloud,
    ipRange = Some("172.16.10.0/24"),
    vswitchId = None
  )

  val rancherManagementSubnet3 = NetworkCreateRequestSubnetsInner(
    networkZone = "fsn1",
    `type` = NetworkCreateRequestSubnetsInnerEnums.Type.`cloud`,
    ipRange = Some("172.16.20.0/24"),
    vswitchId = None
  )

  val rancherManagementSubnet4 = NetworkCreateRequestSubnetsInner(
    networkZone = "fsn1",
    `type` = NetworkCreateRequestSubnetsInnerEnums.Type.server,
    ipRange = Some("172.16.29.0/24"),
    vswitchId = None
  )

//This connects the Load Balancer to the private network/subnet d
  val rancherManagementServerSubnetRegistration =
    AttachLoadBalancerToNetworkRequest(
      network = 123456,
      /* IP to request to be assigned to this Load Balancer; if you do not provide this then you will be auto assigned an IP address */
      ip = Some("172.16.10.7"),
      /* IP range in CIDR block notation of the subnet to attach to.  This allows for auto assigning an IP address for a specific subnet. Providing `ip` that is not part of `ip_range` will result in an error.  */
      ipRange = Some("172.16.10.0/24")
    )

  val rancherManagementTarget = CreateLoadBalancerRequestTargetsInner(
    `type` = CreateLoadBalancerRequestTargetsInnerEnums.Type.`server`,
    ip = None,
    labelSelector = None,
    server = Some(
      LoadBalancerTargetServer1( /* ID of the management server created earlier */ 123456)
    ),
    usePrivateIp = Some(true)
  )

  val rancherManagementlbk8sService = LoadBalancerServiceHTTPSProtocol(
    destinationPort = 6443,
    healthCheck = LoadBalancerServiceHealthCheck(
      interval = 10,
      port = 6443,
      protocol = LoadBalancerServiceHealthCheckEnums.Protocol.tcp,
      retries = 3,
      timeout = 5,
      http = None
    ),
    listenPort = 6443,
    protocol = LoadBalancerServiceHTTPSProtocolEnums.Protocol.https,
    proxyprotocol = false,
    http = LoadBalancerServiceHTTPSConfig(
      cookieName = "",
      cookieLifetime = 0,
      timeoutIdle = 60,
      certificates = Seq.empty,
      redirectHttp = false,
      stickySessions = false
    )
  )

  val rancherManagementlbhttpService = LoadBalancerServiceHTTPSProtocol(
    destinationPort = 80,
    healthCheck = LoadBalancerServiceHealthCheck(
      interval = 10,
      port = 80,
      protocol = LoadBalancerServiceHealthCheckEnums.Protocol.tcp,
      retries = 3,
      timeout = 5,
      http = None
    ),
    listenPort = 80,
    protocol = LoadBalancerServiceHTTPSProtocolEnums.Protocol.https,
    proxyprotocol = false,
    http = LoadBalancerServiceHTTPSConfig(
      cookieName = "",
      cookieLifetime = 0,
      timeoutIdle = 60,
      certificates = Seq.empty,
      redirectHttp = false,
      stickySessions = false
    )
  )

  val rancherManagementlbhttpsService = LoadBalancerServiceHTTPSProtocol(
    destinationPort = 443,
    healthCheck = LoadBalancerServiceHealthCheck(
      interval = 10,
      port = 443,
      protocol = LoadBalancerServiceHealthCheckEnums.Protocol.tcp,
      retries = 3,
      timeout = 5,
      http = None
    ),
    listenPort = 443,
    protocol = LoadBalancerServiceHTTPSProtocolEnums.Protocol.https,
    proxyprotocol = false,
    http = LoadBalancerServiceHTTPSConfig(
      cookieName = "",
      cookieLifetime = 0,
      timeoutIdle = 60,
      certificates = Seq.empty,
      redirectHttp = false,
      stickySessions = false
    )
  )

  val rancherManagementlbrequest = CreateLoadBalancerRequest(
    loadBalancerType = "lb11",
    name = "rancher-management-load-balancer",
    algorithm = Some(
      LoadBalancerAlgorithm(LoadBalancerAlgorithmEnums.Type.`least_connections`)
    ),
    labels = Some(
      Map("environment" -> "production", "role" -> "rancher-management-lb")
    ),
    location = Some("fsn1"),
    network = Some( /* ID of the private network created earlier */ 123456),
    networkZone = None,
    publicInterface = Some(false),
    services = Some(
      Seq(
        rancherManagementlbk8sService,
        rancherManagementlbhttpService,
        rancherManagementlbhttpsService
      )
    ),
    targets = Some(
      Seq(
        rancherManagementTarget
      )
    )
  )

  val attachIsoToServerRequest = AttachServerIsoRequest(
    iso = "ubuntu-24.04"
  )

  val attachServerToNetworkRequest3 = AttachToNetworkRequest(
    network = 123456,
    aliasIps = Some(Seq("172.16.10.8", "192.168.1.1")),
    ip = Some("10.10.4.10"),
    ipRange = Some("10.10.4.0/24")
  )

  val attachVolumeToServerRequest = AttachVolumeRequest(
    assignee = AttachVolumeRequestAssignee(id = 123456, `type` = "server"),
    automount = Some(true)
  )

  val attachLoadBalancerToNetworkRequest4 = AttachLoadBalancerToNetworkRequest(
    network = 123456,
    ip = Some("172.16.10.7"),
    ipRange = Some("172.16.10.0/24")
  )

// 1. Create a Placement Group to ensure hardware diversity
  val k8sPlacementGroup = CreatePlacementGroupRequest(
    name = "k8s-compute-spread",
    `type` = CreatePlacementGroupRequestEnums.Type.spread, // Critical for HA
    labels = Some(Map("stack" -> "production", "tier" -> "control-plane"))
  )

// 2. Production Worker Node Template
  def createWorkerNode(index: Int, networkId: Int, placementGroupId: Int) =
    CreateServerRequest(
      name = s"prod-worker-$index",
      serverType = "cpx31", // Higher performance for production
      image = "ubuntu-24.04",
      location = Some("fsn1"),
      placementGroup = Some(placementGroupId), // Link to placement group
      networks = Some(List(networkId)),
      publicNet = Some(
        CreateServerRequestPublicNet(
          enableIpv4 = Some(false), // No Public IPv4 (Private Only)
          enableIpv6 = Some(false) // No Public IPv6
        )
      ),
      labels = Some(
        Map(
          "role" -> "worker",
          "environment" -> "production",
          "managed-by" -> "scala-iac"
        )
      ),
      userData = Some(
        """#cloud-config
			|package_update: true
			|packages: [open-iscsi, nfs-common]
			|runcmd:
			|  - [systemctl, enable, iscsid]
		""".stripMargin
      )
    )

// 1. Production Health Check (Active monitoring)
  val prodHealthCheck = LoadBalancerServiceHealthCheck(
    protocol = LoadBalancerServiceHealthCheckEnums.Protocol.http,
    port = 80,
    interval = 15,
    timeout = 10,
    retries = 3,
    http = Some(
      LoadBalancerServiceHealthCheckHttp(
        domain = Some("example.com"),
        path = "/healthz",
        response = None,
        statusCodes = Some(Seq("200")),
        tls = Some(false)
      )
    )
  )

// 2. HTTPS Service with SSL and Auto-Redirect
  val productionHttpsService = LoadBalancerServiceHTTPSProtocol(
    protocol = LoadBalancerServiceHTTPSProtocolEnums.Protocol.https,
    listenPort = 443,
    destinationPort = 80, // Internal traffic stays on 80
    healthCheck = prodHealthCheck,
    proxyprotocol = true, // Pass client IP to the server
    http = LoadBalancerServiceHTTPSConfig(
      cookieName = "PRODSESSIONID",
      cookieLifetime = 3600,
      timeoutIdle = 60,
      certificates = Seq(987654),
      redirectHttp = true,
      stickySessions = true
    )
  )

  val prodLoadBalancer = CreateLoadBalancerRequest(
    name = "prod-ingress-lb",
    loadBalancerType = "lb21", // Higher capacity
    algorithm = Some(
      LoadBalancerAlgorithm(LoadBalancerAlgorithmEnums.Type.least_connections)
    ),
    /* ID of the network the Load Balancer should be attached to on creation. */
    network = Some(123456),
    publicInterface = Some(true),
    location = Some("nbg1"),
    services = Some(Seq(productionHttpsService)),
    targets = Some(
      Seq(
        CreateLoadBalancerRequestTargetsInner(
          `type` = CreateLoadBalancerRequestTargetsInnerEnums.Type.label_selector,
          ip = None,
          server = Some(LoadBalancerTargetServer1(123456)),
          labelSelector = Some(LoadBalancerTargetLabelSelector("role=worker,environment=production")),
          usePrivateIp = Some(true)
        )
      )
    )
  )

  // In production, your databases and application servers should never have public IP addresses. You reach them via a Bastion/VPN host

  // 1. The Secure Private Subnet
  val secureSubnet = NetworkCreateRequestSubnetsInner(
    /* Type of subnet.  - `cloud` - Used to connect cloud Servers and Load Balancers. - `server` - Same as the `cloud` type. **Deprecated**, use the `cloud` type instead. - `vswitch` - Used to [connect cloud Servers and Load Balancers with dedicated Servers](https://docs.hetzner.com/cloud/networks/connect-dedi-vswitch).  */
    `type` = NetworkCreateRequestSubnetsInnerEnums.Type.cloud,
    networkZone = "eu-central",
    ipRange = Some("10.0.1.0/24") // Dedicated subnet for databases
  )

  // 2. The Database Firewall (Isolated to Private Network)
  val databaseFirewall = CreateFirewallRequest(
    name = "db-internal-only",
    rules = Some(
      List(
        Rule(
          direction = RuleEnums.Direction.in,
          protocol = RuleEnums.Protocol.tcp,
          port = Some("5432"),
          // ONLY allow traffic from the web-tier subnet, not the whole world
          sourceIps = Some(List("10.0.0.0/24")),
          description = Some("Allow PG access from web tier only")
        ),
        Rule(
          direction = RuleEnums.Direction.out,
          protocol = RuleEnums.Protocol.tcp,
          destinationIps = Some(List("0.0.0.0/0")),
          description = Some("Allow updates")
        )
      )
    )
  )

  // Define subnets for different regions within the same Private Network
  val networkRegions = List(
    NetworkCreateRequestSubnetsInner(
      networkZone = "eu-central",
      `type` = NetworkCreateRequestSubnetsInnerEnums.Type.cloud,
      ipRange = Some("10.0.1.0/24")
    ), // Germany
    NetworkCreateRequestSubnetsInner(
      networkZone = "us-east",
      `type` = NetworkCreateRequestSubnetsInnerEnums.Type.cloud,
      ipRange = Some("10.0.2.0/24")
    ) // USA (Ashburn)
  )

  val globalVPC = NetworkCreateRequest(
    name = "global-production-backbone",
    ipRange = "10.0.0.0/16",
    subnets = Some(networkRegions)
  )

  val databaseVolume = CreateVolumeRequest(
    name = "pg-data-production",
    size = 100, // 100GB NVMe
    location = Some("fsn1"),
    format = Some("ext4"),
    labels = Some(Map("db-cluster" -> "primary"))
  )

  // In your Server Request, reference the volume
  val dbServer = CreateServerRequest(
    image = "ubuntu-24.04",
    name = "db-node-01",
    serverType = "cx31",
    volumes = Some(List(1234567)) // The ID of the volume created above
  )

  // Example: High-performance TCP with Proxy Protocol

  val apiService2 = LoadBalancerServiceHTTPSProtocol(
    protocol = LoadBalancerServiceHTTPSProtocolEnums.Protocol.https,
    listenPort = 443,
    destinationPort = 443,
    proxyprotocol =
      true, // Passes original Client IP to the backend. Without this, your web server logs will show every single visitor as having the same IP address (the LB's private IP).
    healthCheck = LoadBalancerServiceHealthCheck(
      protocol = LoadBalancerServiceHealthCheckEnums.Protocol.tcp,
      port = 443,
      interval = 10,
      timeout = 5,
      retries = 3
    ),
    http = LoadBalancerServiceHTTPSConfig(
      cookieName = "",
      cookieLifetime = 0,
      timeoutIdle = 60,
      certificates = Seq.empty,
      redirectHttp = false,
      stickySessions = false
    )
  )

  val ipsecVpnFirewall = CreateFirewallRequest(
    name = "vpn-gateway-firewall",
    rules = Some(
      List(
        // 1. IKE (Internet Key Exchange) - Initial Handshake
        Rule(
          direction = RuleEnums.Direction.in,
          protocol = RuleEnums.Protocol.udp,
          port = Some("500"),
          sourceIps = Some(List("0.0.0.0/0", "::/0")),
          description = Some("Allow IKE for VPN handshake")
        ),

        // 2. NAT-T (NAT Traversal) - Essential for clients behind routers
        Rule(
          direction = RuleEnums.Direction.in,
          protocol = RuleEnums.Protocol.udp,
          port = Some("4500"),
          sourceIps = Some(List("0.0.0.0/0", "::/0")),
          description = Some("Allow IPsec NAT-Traversal")
        ),

        // 3. ESP (Encapsulating Security Payload) - The Encrypted Data
        // Note: No port is specified because ESP is its own protocol (Layer 3)
        Rule(
          direction = RuleEnums.Direction.in,
          protocol = RuleEnums.Protocol.esp,
          port = None,
          sourceIps = Some(List("0.0.0.0/0", "::/0")),
          description = Some("Allow encrypted ESP traffic")
        ),

        // 4. SSH Management - Restricted to your specific IP for security
        Rule(
          direction = RuleEnums.Direction.in,
          protocol = RuleEnums.Protocol.tcp,
          port = Some("22"),
          sourceIps = Some(List("203.0.113.1/32")), // Use your ACTUAL office/home IP
          description = Some("Secure Admin SSH access")
        )
      )
    )
  )

  // 1. Define the Route
  val officeRoute = ListNetworks200ResponseNetworksInnerRoutesInner(
    destination = "192.168.1.0/24", // Your remote office network
    gateway = "10.10.0.5" // The Private IP of your VPN server
  )

  // 2. Create the Network with the Route
  val networkWithGateway = NetworkCreateRequest(
    name = "prod-network-with-vpn",
    ipRange = "10.10.0.0/16",
    subnets = Some(
      List(
        NetworkCreateRequestSubnetsInner(
          networkZone = "eu-central",
          `type` = NetworkCreateRequestSubnetsInnerEnums.Type.cloud,
          ipRange = Some("10.10.0.0/24")
        )
      )
    ),
    routes = Some(List(officeRoute)),
    labels = Some(Map("environment" -> "production"))
  )
  // Production VPC with Segmented Subnets
  val productionVPC = NetworkCreateRequest(
    name = "production-vpc",
    ipRange = "10.0.0.0/16", // The "Supernet"
    subnets = Some(
      List(
        // 1. PUBLIC TIER
        NetworkCreateRequestSubnetsInner(
          `type` = NetworkCreateRequestSubnetsInnerEnums.Type.cloud,
          networkZone = "eu-central",
          ipRange = Some("10.0.1.0/24")
        ),
        // 2. PRIVATE TIER (Larger range for scaling app nodes)
        NetworkCreateRequestSubnetsInner(
          `type` = NetworkCreateRequestSubnetsInnerEnums.Type.cloud,
          networkZone = "eu-central",
          ipRange = Some("10.0.10.0/22")
        ),
        // 3. DATABASE TIER
        NetworkCreateRequestSubnetsInner(
          `type` = NetworkCreateRequestSubnetsInnerEnums.Type.cloud,
          networkZone = "eu-central",
          ipRange = Some("10.0.20.0/24")
        ),
        // 4. MANAGEMENT TIER (Isolated admin access)
        NetworkCreateRequestSubnetsInner(
          `type` = NetworkCreateRequestSubnetsInnerEnums.Type.cloud,
          networkZone = "eu-central",
          ipRange = Some("10.0.30.0/24")
        )
      )
    )
  )

  val databaseFirewall2 = CreateFirewallRequest(
    name = "db-tier-security",
    rules = Some(
      List(
        Rule(
          direction = RuleEnums.Direction.in,
          protocol = RuleEnums.Protocol.tcp,
          port = Some("5432"), // Postgres
          sourceIps = Some(List("10.0.10.0/22")), // ONLY App Tier
          description = Some("Allow PG access from App Tier only")
        ),
        Rule(
          direction = RuleEnums.Direction.in,
          protocol = RuleEnums.Protocol.tcp,
          port = Some("6379"), // Redis
          sourceIps = Some(List("10.0.10.0/22")),
          description = Some("Allow Redis access from App Tier only")
        )
      )
    )
  )

// A single production Load Balancer often runs multiple services simultaneously. For example:
// 		Service A (HTTP Redirect): Listens on port 80 just to tell users to go to port 443.
// 		Service B (HTTPS App): Listens on port 443 for the actual website traffic.
// 		Service C (API): Listens on port 8443 for a specific mobile API.

  val prodHttpRedirectService = LoadBalancerServiceHTTPSProtocol(
    protocol = LoadBalancerServiceHTTPSProtocolEnums.Protocol.https,
    listenPort = 80,
    destinationPort = 80,
    healthCheck = LoadBalancerServiceHealthCheck(
      protocol = LoadBalancerServiceHealthCheckEnums.Protocol.http,
      port = 80,
      interval = 10,
      timeout = 5,
      retries = 3,
      http = Some(
        LoadBalancerServiceHealthCheckHttp(
          domain = Some("example.com"),
          path = "/",
          response = None,
          statusCodes = Some(Seq("200")),
          tls = Some(false)
        )
      )
    ),
    proxyprotocol = false,
    http = LoadBalancerServiceHTTPSConfig(
      cookieName = "",
      cookieLifetime = 0,
      timeoutIdle = 60,
      certificates = Seq.empty,
      redirectHttp = true,
      stickySessions = false
    )
  )

  val prodHttpsAppService = LoadBalancerServiceHTTPSProtocol(
    protocol = LoadBalancerServiceHTTPSProtocolEnums.Protocol.https,
    listenPort = 443,
    destinationPort = 80,
    healthCheck = LoadBalancerServiceHealthCheck(
      protocol = LoadBalancerServiceHealthCheckEnums.Protocol.http,
      port = 80,
      interval = 10,
      timeout = 5,
      retries = 3,
      http = Some(
        LoadBalancerServiceHealthCheckHttp(
          domain = Some("example.com"),
          path = "/",
          response = None,
          statusCodes = Some(Seq("200")),
          tls = Some(false)
        )
      )
    ),
    proxyprotocol = true,
    http = LoadBalancerServiceHTTPSConfig(
      cookieName = "APPSESSIONID",
      cookieLifetime = 3600,
      timeoutIdle = 60,
      certificates = Seq(987654),
      redirectHttp = false,
      stickySessions = true
    )
  )

  val prodApiService = LoadBalancerServiceHTTPSProtocol(
    protocol = LoadBalancerServiceHTTPSProtocolEnums.Protocol.https,
    listenPort = 8443,
    destinationPort = 8443,
    healthCheck = LoadBalancerServiceHealthCheck(
      protocol = LoadBalancerServiceHealthCheckEnums.Protocol.tcp,
      port = 8443,
      interval = 10,
      timeout = 5,
      retries = 3
    ),
    proxyprotocol = true,
    http = LoadBalancerServiceHTTPSConfig(
      cookieName = "",
      cookieLifetime = 0,
      timeoutIdle = 60,
      certificates = Seq.empty,
      redirectHttp = false,
      stickySessions = false
    )
  )

  val prodLoadBalancer2 = CreateLoadBalancerRequest(
    name = "prod-multi-service-lb",
    loadBalancerType = "lb21",
    algorithm = Some(
      LoadBalancerAlgorithm(LoadBalancerAlgorithmEnums.Type.least_connections)
    ),
    network = Some(123456),
    publicInterface = Some(true),
    location = Some("nbg1"),
    services = Some(
      Seq(
        prodHttpRedirectService,
        prodHttpsAppService,
        prodApiService
      )
    ),
    targets = Some(
      Seq(
        CreateLoadBalancerRequestTargetsInner(
          `type` = CreateLoadBalancerRequestTargetsInnerEnums.Type.label_selector,
          ip = None,
          server = Some(LoadBalancerTargetServer1(123456)),
          labelSelector = Some(LoadBalancerTargetLabelSelector("role=web,environment=production")),
          usePrivateIp = Some(true)
        )
      )
    )
  )

  val kubelbTarget = CreateLoadBalancerRequestTargetsInner(
    `type` = CreateLoadBalancerRequestTargetsInnerEnums.Type.`server`,
    ip = None,
    labelSelector = None,
    server = Some(
      LoadBalancerTargetServer1( /* ID of one of your Kubernetes servers */ 123456)
    ),
    usePrivateIp = Some(true)
  )
  val kubeNetworkRequest = NetworkCreateRequest(
    name = "kube-network",
    ipRange = "10.0.0.0/16",
    labels = Some(
      Map("environment" -> "production", "role" -> "kube-network")
    )
  )

  val kubeLoadBalancerRequest = CreateLoadBalancerRequest(
    loadBalancerType = "lb11",
    name = "kube-load-balancer",
    algorithm = Some(
      LoadBalancerAlgorithm(LoadBalancerAlgorithmEnums.Type.`least_connections`)
    ),
    labels = Some(
      Map("environment" -> "production", "role" -> "kube-load-balancer")
    ),
    location = Some("fsn1"),
    network = Some( /* ID of the private network created earlier */ 123456),
    networkZone = None,
    publicInterface = Some(false),
    services = Some(
      Seq(
        LoadBalancerServiceHTTPSProtocol(
          destinationPort = 6443,
          healthCheck = LoadBalancerServiceHealthCheck(
            interval = 10,
            port = 6443,
            protocol = LoadBalancerServiceHealthCheckEnums.Protocol.tcp,
            retries = 3,
            timeout = 5,
            http = None
          ),
          listenPort = 6443,
          protocol = LoadBalancerServiceHTTPSProtocolEnums.Protocol.https,
          proxyprotocol = false,
          http = LoadBalancerServiceHTTPSConfig(
            cookieName = "",
            cookieLifetime = 0,
            timeoutIdle = 60,
            certificates = Seq.empty,
            redirectHttp = false,
            stickySessions = false
          )
        )
      )
    ),
    targets = Some(
      Seq(
        kubelbTarget
      )
    )
  )

  val kubeSubnetCommon = NetworkCreateRequestSubnetsInner(
    networkZone = "eu-central",
    `type` = NetworkCreateRequestSubnetsInnerEnums.Type.`cloud`,
    ipRange = Some("10.0.7.0/24"),
    vswitchId = None
  )

  val kubeSubnetServers = NetworkCreateRequestSubnetsInner(
    networkZone = "eu-central",
    `type` = NetworkCreateRequestSubnetsInnerEnums.Type.`cloud`,
    ipRange = Some("10.0.8.0/24"),
    vswitchId = None
  )

  val kubeSubnetWorkers = NetworkCreateRequestSubnetsInner(
    networkZone = "eu-central",
    `type` = NetworkCreateRequestSubnetsInnerEnums.Type.`cloud`,
    ipRange = Some("10.0.9.0/24"),
    vswitchId = None
  )

  val kubeFirewall = CreateFirewallRequest(
    name = "kube-firewall",
    rules = Some(
      List(
        Rule(
          direction = RuleEnums.Direction.in,
          protocol = RuleEnums.Protocol.icmp,
          sourceIps = Some(List("10.0.0.0/16")),
          description = Some("Allow ICMP within the VPC")
        ),
        Rule(
          direction = RuleEnums.Direction.in,
          protocol = RuleEnums.Protocol.tcp,
          port = Some("443"),
          sourceIps = Some(List("10.0.0.0/16")),
          description = Some("Allow secure web traffic")
        ),
        Rule(
          direction = RuleEnums.Direction.in,
          protocol = RuleEnums.Protocol.tcp,
          port = Some("80"),
          sourceIps = Some(List("10.0.0.0/16")),
          description = Some("Allow insecure web traffic")
        ),
        Rule(
          direction = RuleEnums.Direction.in,
          protocol = RuleEnums.Protocol.tcp,
          port = Some("22"),
          sourceIps = Some(List("10.0.0.0/16")),
          description = Some("Allow SSH within the VPC")
        ),
        Rule(
          direction = RuleEnums.Direction.in,
          protocol = RuleEnums.Protocol.tcp,
          port = Some("6443"),
          sourceIps = Some(List("10.0.0.0/16")),
          description = Some("Allow Kubernetes cluster internal communication")
        ),
        Rule(
          direction = RuleEnums.Direction.in,
          protocol = RuleEnums.Protocol.udp,
          port = Some("8472"),
          sourceIps = Some(List("10.0.0.0/16")),
          description = Some("Allow Kubernetes VXLAN communication")
        ),
        Rule(
          direction = RuleEnums.Direction.in,
          protocol = RuleEnums.Protocol.tcp,
          port = Some("10250"),
          sourceIps = Some(List("10.0.0.0/16")),
          description = Some("Allow Kubernetes kubelet API communication")
        ),
        Rule(
          direction = RuleEnums.Direction.in,
          protocol = RuleEnums.Protocol.udp,
          port = Some("2379-2380"),
          sourceIps = Some(List("10.0.0.0/16")),
          description = Some("Allow Kubernetes etcd server communication")
        )
      )
    )
  )

  val kubelb = CreateLoadBalancerRequest(
    loadBalancerType = "lb11",
    name = "kube-lb",
    algorithm = Some(
      LoadBalancerAlgorithm(LoadBalancerAlgorithmEnums.Type.`least_connections`)
    ),
    labels = Some(
      Map("environment" -> "production", "role" -> "kube-lb")
    ),
    location = Some("fsn1"),
    network = Some( /* ID of the private network created earlier */ 123456),
    networkZone = None,
    publicInterface = Some(false),
    services = Some(
      Seq(
        LoadBalancerServiceHTTPSProtocol(
          destinationPort = 6443,
          healthCheck = LoadBalancerServiceHealthCheck(
            interval = 10,
            port = 6443,
            protocol = LoadBalancerServiceHealthCheckEnums.Protocol.tcp,
            retries = 3,
            timeout = 5,
            http = None
          ),
          listenPort = 6443,
          protocol = LoadBalancerServiceHTTPSProtocolEnums.Protocol.https,
          proxyprotocol = false,
          http = LoadBalancerServiceHTTPSConfig(
            cookieName = "",
            cookieLifetime = 0,
            timeoutIdle = 60,
            certificates = Seq.empty,
            redirectHttp = false,
            stickySessions = false
          )
        )
      )
    ),
    targets = Some(
      Seq(
        kubelbTarget
      )
    )
  )

  val kubelbNetwork = AttachLoadBalancerToNetworkRequest(
    network = 123456,
    ip = Some("10.0.0.90"),
    ipRange = Some("10.0.0.0/16")
  )

  val kubelbservice = LoadBalancerServiceHTTPSProtocol(
    destinationPort = 6443,
    healthCheck = LoadBalancerServiceHealthCheck(
      interval = 10,
      port = 6443,
      protocol = LoadBalancerServiceHealthCheckEnums.Protocol.tcp,
      retries = 3,
      timeout = 5,
      http = None
    ),
    listenPort = 6443,
    protocol = LoadBalancerServiceHTTPSProtocolEnums.Protocol.https,
    proxyprotocol = false,
    http = LoadBalancerServiceHTTPSConfig(
      cookieName = "",
      cookieLifetime = 0,
      timeoutIdle = 60,
      certificates = Seq.empty,
      redirectHttp = false,
      stickySessions = false
    )
  )

  val kubelbservicehttp = LoadBalancerServiceHTTPSProtocol(
    destinationPort = 80,
    healthCheck = LoadBalancerServiceHealthCheck(
      interval = 10,
      port = 80,
      protocol = LoadBalancerServiceHealthCheckEnums.Protocol.tcp,
      retries = 3,
      timeout = 5,
      http = None
    ),
    listenPort = 80,
    protocol = LoadBalancerServiceHTTPSProtocolEnums.Protocol.https,
    proxyprotocol = false,
    http = LoadBalancerServiceHTTPSConfig(
      cookieName = "",
      cookieLifetime = 0,
      timeoutIdle = 60,
      certificates = Seq.empty,
      redirectHttp = false,
      stickySessions = false
    )
  )

//firewall_attachment
  val bulkNetworkAttachments = (1 to 10).map(x =>
    AttachToNetworkRequest(
      network = 123456,
      aliasIps = Some(Seq(s"10.0.1.${10 + x}")),
      ip = Some(s"10.0.1.${10 + x}"),
      ipRange = Some("10.0.1.0/24")
    )
  )

  val dedicatedServerTarget = LoadBalancerTargetTypeIP(
    `type` = LoadBalancerTargetTypeIPEnums.Type.ip,
    ip = LoadBalancerTargetIP(ip = "10.0.20.55"), // The IP of your bare-metal server
    healthStatus = Seq.empty
  )

// Adding it to a Load Balancer
  val addTargetRequest = CreateLoadBalancerRequestTargetsInner(
    `type` = CreateLoadBalancerRequestTargetsInnerEnums.Type.ip,
    ip = Some(LoadBalancerTargetIP(ip = "10.0.20.55")),
    labelSelector = None,
    server = None,
    usePrivateIp = None
  )

  val mainLoadBalancer = CreateLoadBalancerRequest(
    loadBalancerType = "lb11",
    name = "main-load-balancer",
    algorithm = Some(
      LoadBalancerAlgorithm(LoadBalancerAlgorithmEnums.Type.`least_connections`)
    ),
    labels = Some(
      Map("environment" -> "production", "role" -> "main-load-balancer")
    ),
    location = Some("fsn1"),
    network = Some( /* ID of the private network created earlier */ 123456),
    networkZone = None,
    publicInterface = Some(false),
    services = Some(
      Seq(
        LoadBalancerServiceHTTPSProtocol(
          destinationPort = 80,
          healthCheck = LoadBalancerServiceHealthCheck(
            interval = 10,
            port = 80,
            protocol = LoadBalancerServiceHealthCheckEnums.Protocol.tcp,
            retries = 3,
            timeout = 5,
            http = None
          ),
          listenPort = 80,
          protocol = LoadBalancerServiceHTTPSProtocolEnums.Protocol.https,
          proxyprotocol = false,
          http = LoadBalancerServiceHTTPSConfig(
            cookieName = "",
            cookieLifetime = 0,
            timeoutIdle = 60,
            certificates = Seq.empty,
            redirectHttp = false,
            stickySessions = false
          )
        )
      )
    ),
    targets = Some(
      Seq(
        CreateLoadBalancerRequestTargetsInner(
          `type` = CreateLoadBalancerRequestTargetsInnerEnums.Type.`server`,
          ip = None,
          labelSelector = None,
          server = Some(
            LoadBalancerTargetServer1( /* ID of one of your servers */ 123456)
          ),
          usePrivateIp = Some(true)
        )
      )
    )
  )

  val mainNetwork = NetworkCreateRequest(
    name = "main-network",
    ipRange = "10.0.0.0/16",
    labels = Some(
      Map("environment" -> "production", "role" -> "main-network")
    )
  )

  val mainSubnet = NetworkCreateRequestSubnetsInner(
    networkZone = "eu-central",
    `type` = NetworkCreateRequestSubnetsInnerEnums.Type.`cloud`,
    ipRange = Some("10.0.1.0/24"),
    vswitchId = None
  )

  val attachMainLbToNetwork = AttachLoadBalancerToNetworkRequest(
    network = 123456,
    ip = Some("10.0.1.5"),
    ipRange = Some("10.0.1.0/24")
  )

//firewall rule to allow requests only from cloudflare ips

  val cloudflareFirewall = CreateFirewallRequest(
    name = "cloudflare-only-firewall",
    rules = Some(
      List(
        Rule(
          direction = RuleEnums.Direction.in,
          protocol = RuleEnums.Protocol.tcp,
          port = Some("80"),
          sourceIps = Some(
            List(
              "103.21.244.0/22",
              "103.22.200.0/22",
              "103.31.4.0/22",
              "104.16.0.0/13",
              "104.24.0.0/14",
              "108.162.192.0/18",
              "131.0.72.0/22",
              "141.101.64.0/18",
              "162.158.0.0/15",
              "172.64.0.0/13",
              "173.245.48.0/20",
              "188.114.96.0/20",
              "190.93.240.0/20",
              "197.234.240.0/22",
              "198.41.128.0/17"
            )
          ),
          description = Some("Allow HTTP traffic from Cloudflare IPs only")
        )
      )
    )
  )

  val ingressDefaultServiceHttp = LoadBalancerServiceHTTPSProtocol(
    destinationPort = 8080,
    healthCheck = LoadBalancerServiceHealthCheck(
      interval = 10,
      port = 8080,
      protocol = LoadBalancerServiceHealthCheckEnums.Protocol.tcp,
      retries = 3,
      timeout = 5,
      http = None
    ),
    listenPort = 80,
    protocol = LoadBalancerServiceHTTPSProtocolEnums.Protocol.https,
    proxyprotocol = true,
    http = LoadBalancerServiceHTTPSConfig(
      cookieName = "",
      cookieLifetime = 0,
      timeoutIdle = 60,
      certificates = Seq.empty,
      redirectHttp = false,
      stickySessions = false
    )
  )

  val ingressDefaultServiceHttps = LoadBalancerServiceHTTPSProtocol(
    destinationPort = 8080,
    healthCheck = LoadBalancerServiceHealthCheck(
      interval = 10,
      port = 8080,
      protocol = LoadBalancerServiceHealthCheckEnums.Protocol.tcp,
      retries = 3,
      timeout = 5,
      http = None
    ),
    listenPort = 443,
    protocol = LoadBalancerServiceHTTPSProtocolEnums.Protocol.https,
    proxyprotocol = true,
    http = LoadBalancerServiceHTTPSConfig(
      cookieName = "",
      cookieLifetime = 0,
      timeoutIdle = 60,
      certificates = Seq.empty,
      redirectHttp = false,
      stickySessions = false
    )
  )

  val k3sapiLoadBalancer = CreateLoadBalancerRequest(
    loadBalancerType = "lb11",
    name = "k3s-api-load-balancer",
    algorithm = Some(
      LoadBalancerAlgorithm(LoadBalancerAlgorithmEnums.Type.`least_connections`)
    ),
    labels = Some(
      Map("environment" -> "production", "role" -> "k3s-api-lb")
    ),
    location = Some("fsn1"),
    network = Some( /* ID of the private network created earlier */ 123456),
    networkZone = None,
    publicInterface = Some(false),
    services = Some(
      Seq(
        LoadBalancerServiceHTTPSProtocol(
          destinationPort = 6443,
          healthCheck = LoadBalancerServiceHealthCheck(
            interval = 10,
            port = 6443,
            protocol = LoadBalancerServiceHealthCheckEnums.Protocol.tcp,
            retries = 3,
            timeout = 5,
            http = None
          ),
          listenPort = 6443,
          protocol = LoadBalancerServiceHTTPSProtocolEnums.Protocol.https,
          proxyprotocol = false,
          http = LoadBalancerServiceHTTPSConfig(
            cookieName = "",
            cookieLifetime = 0,
            timeoutIdle = 60,
            certificates = Seq.empty,
            redirectHttp = false,
            stickySessions = false
          )
        )
      )
    ),
    targets = Some(
      Seq(
        CreateLoadBalancerRequestTargetsInner(
          `type` = CreateLoadBalancerRequestTargetsInnerEnums.Type.`server`,
          ip = None,
          labelSelector = None,
          server = Some(
            LoadBalancerTargetServer1( /* ID of one of your Kubernetes servers */ 123456)
          ),
          usePrivateIp = Some(true)
        )
      )
    )
  )

  val attachK3sApiLbToNetwork = AttachLoadBalancerToNetworkRequest(
    network = 123456,
    ip = Some("10.10.0.3"),
    ipRange = Some("10.10.0.0/24")
  )

  val k3sIngressDefaultLbToNetwork = AttachLoadBalancerToNetworkRequest(
    network = 123456,
    ip = Some("10.10.0.4"),
    ipRange = Some("10.10.0.0/24")
  )

  val apiLoadBalancer = CreateLoadBalancerRequest(
    loadBalancerType = "lb11",
    name = "api-load-balancer",
    algorithm = Some(
      LoadBalancerAlgorithm(LoadBalancerAlgorithmEnums.Type.`least_connections`)
    ),
    labels = Some(
      Map("environment" -> "production", "role" -> "api-lb")
    ),
    location = Some("fsn1"),
    network = Some( /* ID of the private network created earlier */ 123456),
    networkZone = None,
    publicInterface = Some(false),
    services = Some(
      Seq(
        LoadBalancerServiceHTTPSProtocol(
          destinationPort = 6443,
          healthCheck = LoadBalancerServiceHealthCheck(
            interval = 10,
            port = 6443,
            protocol = LoadBalancerServiceHealthCheckEnums.Protocol.tcp,
            retries = 3,
            timeout = 5,
            http = None
          ),
          listenPort = 6443,
          protocol = LoadBalancerServiceHTTPSProtocolEnums.Protocol.https,
          proxyprotocol = false,
          http = LoadBalancerServiceHTTPSConfig(
            cookieName = "",
            cookieLifetime = 0,
            timeoutIdle = 60,
            certificates = Seq.empty,
            redirectHttp = false,
            stickySessions = false
          )
        )
      )
    ),
    targets = Some(
      Seq(
        CreateLoadBalancerRequestTargetsInner(
          `type` = CreateLoadBalancerRequestTargetsInnerEnums.Type.`server`,
          ip = None,
          labelSelector = None,
          server = Some(
            LoadBalancerTargetServer1( /* ID of one of your Kubernetes servers */ 123456)
          ),
          usePrivateIp = Some(true)
        )
      )
    )
  )

  val ingressLoadBalancer = CreateLoadBalancerRequest(
    loadBalancerType = "lb11",
    name = "ingress-load-balancer",
    algorithm = Some(
      LoadBalancerAlgorithm(LoadBalancerAlgorithmEnums.Type.`least_connections`)
    ),
    labels = Some(
      Map("environment" -> "production", "role" -> "ingress-lb")
    ),
    location = Some("fsn1"),
    network = Some( /* ID of the private network created earlier */ 123456),
    networkZone = None,
    publicInterface = Some(false),
    services = Some(
      Seq(
        LoadBalancerServiceHTTPSProtocol(
          destinationPort = 443,
          healthCheck = LoadBalancerServiceHealthCheck(
            interval = 10,
            port = 443,
            protocol = LoadBalancerServiceHealthCheckEnums.Protocol.tcp,
            retries = 3,
            timeout = 5,
            http = None
          ),
          listenPort = 443,
          protocol = LoadBalancerServiceHTTPSProtocolEnums.Protocol.https,
          proxyprotocol = false,
          http = LoadBalancerServiceHTTPSConfig(
            cookieName = "",
            cookieLifetime = 0,
            timeoutIdle = 60,
            certificates = Seq.empty,
            redirectHttp = false,
            stickySessions = false
          )
        )
      )
    ),
    targets = Some(
      Seq(
        CreateLoadBalancerRequestTargetsInner(
          `type` = CreateLoadBalancerRequestTargetsInnerEnums.Type.`server`,
          ip = None,
          labelSelector = None,
          server = Some(
            LoadBalancerTargetServer1( /* ID of one of your Kubernetes servers */ 123456)
          ),
          usePrivateIp = Some(true)
        )
      )
    )
  )

  val attachApiLbToNetwork = AttachLoadBalancerToNetworkRequest(
    network = 123456,
    ip = Some("10.10.0.3"),
    ipRange = Some("10.10.0.0/24")
  )

  val apiLoadBalancerTarget = CreateLoadBalancerRequestTargetsInner(
    `type` = CreateLoadBalancerRequestTargetsInnerEnums.Type.label_selector,
    ip = None,
    labelSelector = Some(LoadBalancerTargetLabelSelector("lb=api")),
    server = Some(
      LoadBalancerTargetServer1( /* ID of one of your Kubernetes servers */ 123456)
    ),
    usePrivateIp = Some(true)
  )

  val ingressLoadBalancerTarget = CreateLoadBalancerRequestTargetsInner(
    `type` = CreateLoadBalancerRequestTargetsInnerEnums.Type.label_selector,
    ip = None,
    labelSelector = Some(LoadBalancerTargetLabelSelector("lb=ingress")),
    server = Some(
      LoadBalancerTargetServer1( /* ID of one of your Kubernetes servers */ 123456)
    ),
    usePrivateIp = Some(true)
  )

  val apiLoadBalancerService6443 = LoadBalancerServiceHTTPSProtocol(
    destinationPort = 6443,
    healthCheck = LoadBalancerServiceHealthCheck(
      interval = 10,
      port = 6443,
      protocol = LoadBalancerServiceHealthCheckEnums.Protocol.tcp,
      retries = 3,
      timeout = 5,
      http = None
    ),
    listenPort = 6443,
    protocol = LoadBalancerServiceHTTPSProtocolEnums.Protocol.https,
    proxyprotocol = false,
    http = LoadBalancerServiceHTTPSConfig(
      cookieName = "",
      cookieLifetime = 0,
      timeoutIdle = 60,
      certificates = Seq.empty,
      redirectHttp = false,
      stickySessions = false
    )
  )

  val apiLoadBalancerService80 = LoadBalancerServiceHTTPSProtocol(
    destinationPort = 80,
    healthCheck = LoadBalancerServiceHealthCheck(
      interval = 10,
      port = 80,
      protocol = LoadBalancerServiceHealthCheckEnums.Protocol.tcp,
      retries = 3,
      timeout = 5,
      http = None
    ),
    listenPort = 80,
    protocol = LoadBalancerServiceHTTPSProtocolEnums.Protocol.https,
    proxyprotocol = false,
    http = LoadBalancerServiceHTTPSConfig(
      cookieName = "",
      cookieLifetime = 0,
      timeoutIdle = 60,
      certificates = Seq.empty,
      redirectHttp = false,
      stickySessions = false
    )
  )

  val ingressLoadBalancerService443 = LoadBalancerServiceHTTPSProtocol(
    destinationPort = 443,
    healthCheck = LoadBalancerServiceHealthCheck(
      interval = 10,
      port = 443,
      protocol = LoadBalancerServiceHealthCheckEnums.Protocol.tcp,
      retries = 3,
      timeout = 5,
      http = None
    ),
    listenPort = 443,
    protocol = LoadBalancerServiceHTTPSProtocolEnums.Protocol.https,
    proxyprotocol = false,
    http = LoadBalancerServiceHTTPSConfig(
      cookieName = "",
      cookieLifetime = 0,
      timeoutIdle = 60,
      certificates = Seq.empty,
      redirectHttp = false,
      stickySessions = false
    )
  )

  val ingressLoadBalancerService22623 = LoadBalancerServiceHTTPSProtocol(
    destinationPort = 22623,
    healthCheck = LoadBalancerServiceHealthCheck(
      interval = 10,
      port = 22623,
      protocol = LoadBalancerServiceHealthCheckEnums.Protocol.tcp,
      retries = 3,
      timeout = 5,
      http = None
    ),
    listenPort = 22623,
    protocol = LoadBalancerServiceHTTPSProtocolEnums.Protocol.https,
    proxyprotocol = false,
    http = LoadBalancerServiceHTTPSConfig(
      cookieName = "",
      cookieLifetime = 0,
      timeoutIdle = 60,
      certificates = Seq.empty,
      redirectHttp = false,
      stickySessions = false
    )
  )

  val kubeMasterServer1 = CreateServerRequest(
    image = "ubuntu-24.04",
    name = "kube-master-01",
    serverType = "cx31",
    automount = Some(true),
    firewalls = None,
    labels = Some(
      Map(
        "role" -> "kube-master",
        "environment" -> "production",
        "node" -> "master"
      )
    ),
    location = Some("nbg1"),
    networks = Some(List(123456)),
    placementGroup = None,
    publicNet = Some(
      CreateServerRequestPublicNet(
        enableIpv4 = Some(true),
        enableIpv6 = Some(false),
        ipv4 = None,
        ipv6 = None
      )
    ),
    sshKeys = Some(List("my-ssh-key")),
    startAfterCreate = Some(true),
    userData = None,
    volumes = Some(List(123456))
  )

  val masterLoadBalancer = CreateLoadBalancerRequest(
    loadBalancerType = "lb11",
    name = "kube-master-lb",
    algorithm = Some(
      LoadBalancerAlgorithm(LoadBalancerAlgorithmEnums.Type.`least_connections`)
    ),
    labels = Some(
      Map("environment" -> "production", "role" -> "kube-master-lb")
    ),
    location = Some("fsn1"),
    network = Some( /* ID of the private network created earlier */ 123456),
    networkZone = None,
    publicInterface = Some(false),
    services = Some(
      Seq(
        LoadBalancerServiceHTTPSProtocol(
          destinationPort = 6443,
          healthCheck = LoadBalancerServiceHealthCheck(
            interval = 10,
            port = 6443,
            protocol = LoadBalancerServiceHealthCheckEnums.Protocol.tcp,
            retries = 3,
            timeout = 5,
            http = None
          ),
          listenPort = 6443,
          protocol = LoadBalancerServiceHTTPSProtocolEnums.Protocol.https,
          proxyprotocol = false,
          http = LoadBalancerServiceHTTPSConfig(
            cookieName = "",
            cookieLifetime = 0,
            timeoutIdle = 60,
            certificates = Seq.empty,
            redirectHttp = false,
            stickySessions = false
          )
        )
      )
    ),
    targets = Some(
      Seq(
        CreateLoadBalancerRequestTargetsInner(
          `type` = CreateLoadBalancerRequestTargetsInnerEnums.Type.`server`,
          ip = None,
          labelSelector = None,
          server = Some(
            LoadBalancerTargetServer1(
              /* ID of one of your Kubernetes master servers */ 123456
            )
          ),
          usePrivateIp = Some(true)
        )
      )
    )
  )

  val kubeNetworkRegions = List(
    NetworkCreateRequestSubnetsInner(
      networkZone = "eu-central",
      `type` = NetworkCreateRequestSubnetsInnerEnums.Type.cloud,
      ipRange = Some("10.10.1.0/24")
    ),
    NetworkCreateRequestSubnetsInner(
      networkZone = "us-west",
      `type` = NetworkCreateRequestSubnetsInnerEnums.Type.cloud,
      ipRange = Some("10.10.2.0/24")
    ),
    NetworkCreateRequestSubnetsInner(
      networkZone = "asia-east",
      `type` = NetworkCreateRequestSubnetsInnerEnums.Type.cloud,
      ipRange = Some("10.10.3.0/24")
    )
  )

  val kubeNetwork = NetworkCreateRequest(
    name = "global-kube-network",
    ipRange = "10.10.0.0/16",
    subnets = Some(kubeNetworkRegions),
    labels = Some(Map("environment" -> "production", "role" -> "kube-network"))
  )

  val masterLoadBalancerTarget = CreateLoadBalancerRequestTargetsInner(
    `type` = CreateLoadBalancerRequestTargetsInnerEnums.Type.label_selector,
    ip = None,
    labelSelector = Some(LoadBalancerTargetLabelSelector("role=kube-master")),
    server = Some(
      LoadBalancerTargetServer1( /* ID of one of your Kubernetes master servers */ 123456)
    ),
    usePrivateIp = Some(true)
  )

  val masterLoadBalancerService6443 = LoadBalancerServiceHTTPSProtocol(
    destinationPort = 6443,
    healthCheck = LoadBalancerServiceHealthCheck(
      interval = 10,
      port = 6443,
      protocol = LoadBalancerServiceHealthCheckEnums.Protocol.tcp,
      retries = 3,
      timeout = 5,
      http = None
    ),
    listenPort = 6443,
    protocol = LoadBalancerServiceHTTPSProtocolEnums.Protocol.https,
    proxyprotocol = false,
    http = LoadBalancerServiceHTTPSConfig(
      cookieName = "",
      cookieLifetime = 0,
      timeoutIdle = 60,
      certificates = Seq.empty,
      redirectHttp = false,
      stickySessions = false
    )
  )
  val attachMasterLbToNetwork = AttachLoadBalancerToNetworkRequest(
    network = 123456,
    ip = Some("10.10.1.10"),
    ipRange = Some("10.10.1.0/24")
  )

  val masterFirewall = CreateFirewallRequest(
    name = "kube-master-firewall",
    rules = Some(
      List(
        Rule(
          direction = RuleEnums.Direction.in,
          protocol = RuleEnums.Protocol.tcp,
          port = Some("6443"),
          sourceIps = Some(List("10.0.0.0/16")),
          description = Some("Allow Kubernetes API traffic from VPC")
        ),
        Rule(
          direction = RuleEnums.Direction.in,
          protocol = RuleEnums.Protocol.tcp,
          port = Some("22"),
          sourceIps = Some(List("10.0.0.0/16")),
          description = Some("Allow SSH within the VPC")
        ),
        Rule(
          direction = RuleEnums.Direction.in,
          protocol = RuleEnums.Protocol.udp,
          port = Some("9345"),
          sourceIps = Some(List("10.0.0.0/16")),
          description = Some("Allow UDP traffic within the VPC")
        )
      )
    )
  )

  val redisVolume = CreateVolumeRequest(
    name = "redis-data-volume",
    size = 100, // 100 GB for Redis data
    automount = Some(true),
    format = Some("xfs"),
    labels = Some(
      Map(
        "role" -> "redis",
        "environment" -> "production",
        "purpose" -> "data-storage/cache"
      )
    ),
    location = Some("nbg1"),
    server = Some( /* ID of your Redis server */ 123456)
  )

  val postgresVolume = CreateVolumeRequest(
    name = "postgres-data-volume",
    size = 200, // 200 GB for Postgres data
    automount = Some(true),
    format = Some("xfs"),
    labels = Some(
      Map(
        "role" -> "postgres",
        "environment" -> "production",
        "purpose" -> "data-storage/database"
      )
    ),
    location = Some("nbg1"),
    server = Some( /* ID of your Postgres server */ 123456)
  )
  val k8sSubnet = NetworkCreateRequestSubnetsInner(
    networkZone = "eu-central",
    `type` = NetworkCreateRequestSubnetsInnerEnums.Type.cloud,
    ipRange = Some("10.0.1.0/24")
  )

  val databaseSubnet = NetworkCreateRequestSubnetsInner(
    networkZone = "eu-central",
    `type` = NetworkCreateRequestSubnetsInnerEnums.Type.cloud,
    ipRange = Some("10.0.2.0/24")
  )

  val k8sFirewall = CreateFirewallRequest(
    name = "k8s-nodes-firewall",
    rules = Some(
      List(
        Rule(
          direction = RuleEnums.Direction.in,
          protocol = RuleEnums.Protocol.tcp,
          port = Some("22"),
          sourceIps = Some(
            List("management-ip-1/32", "management-ip-2/32")
          ),
          description = Some("Allow SSH from management IPs only")
        ),
        Rule(
          direction = RuleEnums.Direction.in,
          protocol = RuleEnums.Protocol.tcp,
          port = None,
          sourceIps = Some(List("10.0.0.0/16")),
          description = Some("Allow all internal TCP traffic within the VPC")
        ),
        Rule(
          direction = RuleEnums.Direction.in,
          protocol = RuleEnums.Protocol.tcp,
          port = Some("6443"),
          sourceIps = Some(
            List("management-ip-1/32", "management-ip-2/32")
          ),
          description = Some("Allow Kubernetes API access from management IPs only")
        ),
        Rule(
          direction = RuleEnums.Direction.in,
          protocol = RuleEnums.Protocol.tcp,
          port = None,
          sourceIps = Some(List("0.0.0.0/0")),
          description = Some("Allow all outbound TCP traffic")
        ),
        Rule(
          direction = RuleEnums.Direction.in,
          protocol = RuleEnums.Protocol.udp,
          port = None,
          sourceIps = Some(List("0.0.0.0/0")),
          description = Some("Allow all outbound UDP traffic")
        ),
        Rule(
          direction = RuleEnums.Direction.in,
          protocol = RuleEnums.Protocol.icmp,
          sourceIps = Some(List("0.0.0.0/0")),
          description = Some("Allow all outbound ICMP traffic")
        )
      )
    )
  )

  val clusterFirewall: CreateFirewallRequest = CreateFirewallRequest(
    name = "k8s-cluster-firewall",
    rules = Some(
      List(
        Rule(
          direction = RuleEnums.Direction.in,
          protocol = RuleEnums.Protocol.icmp,
          sourceIps = Some(List("0.0.0.0/0")),
          description = Some("Allow ICMP from anywhere")
        ),
        Rule(
          direction = RuleEnums.Direction.in,
          protocol = RuleEnums.Protocol.tcp,
          port = None,
          sourceIps = Some(List("192.168.0.0/16")),
          description = Some("Allow all TCP within the cluster network")
        ),
        Rule(
          direction = RuleEnums.Direction.in,
          protocol = RuleEnums.Protocol.udp,
          port = None,
          sourceIps = Some(List("192.168.0.0/16")),
          description = Some("Allow all UDP within the cluster network")
        ),
        Rule(
          direction = RuleEnums.Direction.in,
          protocol = RuleEnums.Protocol.tcp,
          port = Some("22"),
          sourceIps = Some(List("management-ip-1/32", "management-ip-2/32")),
          description = Some("Allow SSH from management IPs only")
        ),
        Rule(
          direction = RuleEnums.Direction.in,
          protocol = RuleEnums.Protocol.tcp,
          port = Some("30000-32767"),
          sourceIps = Some(List("0.0.0.0/0")),
          description = Some("Allow NodePorts from any")
        )
      )
    )
  )

//prefix for cloud resources
  val clusterName = "my-k8s-cluster"

// subject alternative names for the API Server signing cert.
  val apiServerAlternativeNames = List(
    "k8s-api.my-domain.com",
    "internal-k8s-api.my-domain.com"
  )

// List of SSH keys that will have access to the server. If none are given, existing SSH keys in Hetzner will be used.
  val sshKeys = List("my-ssh-key")

// Selector to use when automatically pulling existing SSH keys.
  val sshKeySelector = "role=admin"

// SSH port to be used to provision instances
  val sshPort = 22

// E2E tests specific variable to disable usage of any loadbalancer in front of kubeapi-server
  val disableKubeapiLoadbalancer = false

// IP range to use for private network
  val ipRange = "192.16.0.0/16"

//IP range to use for the cloud instances
  val ipRangeCloud = "192.168.0.0/17"

// List of IPs that are allowed to connect to the control instances
  val controlPlaneSourceIps = List.empty[String]

// Network zone to use for private network
  val networkZone = "eu-central"

  // clients.HetznerClient.servers.listServers(
  //   "token",
  //   None,
  //   None,
  //   List.empty,
  //   List.empty
  // )

  val privateNetwork3 = NetworkCreateRequest(
    name = "kubernetes-cluster",
    ipRange = "10.0.0.0/16"
  )

  val privateSubnet3 = NetworkCreateRequestSubnetsInner(
    networkZone = "eu-central",
    `type` = NetworkCreateRequestSubnetsInnerEnums.Type.`cloud`,
    ipRange = Some("10.0.1.0/24")
  )

//Set the Cluster CIDR to 10.244.0.0/16

  val webLoadBalancer = CreateLoadBalancerRequest(
    loadBalancerType = "lb11",
    name = "web-load-balancer",
    algorithm = Some(
      LoadBalancerAlgorithm(LoadBalancerAlgorithmEnums.Type.`round_robin`)
    ),
    labels = Some(
      Map("type" -> "web")
    ),
    location = Some("nbg1"),
    network = Some( /* ID of the private network created earlier */ 123456),
    networkZone = None,
    publicInterface = Some(true),
    services = Some(
      Seq(
        LoadBalancerServiceHTTPSProtocol(
          destinationPort = 80,
          healthCheck = LoadBalancerServiceHealthCheck(
            interval = 10,
            port = 80,
            protocol = LoadBalancerServiceHealthCheckEnums.Protocol.http,
            retries = 3,
            timeout = 10,
            http = Some(
              LoadBalancerServiceHealthCheckHttp(
                domain = Some("example.com"),
                path = "/",
                response = None,
                statusCodes = Some(Seq("2??", "3??")),
                tls = Some(false)
              )
            )
          ),
          listenPort = 80,
          protocol = LoadBalancerServiceHTTPSProtocolEnums.Protocol.https,
          proxyprotocol = false,
          http = LoadBalancerServiceHTTPSConfig(
            cookieName = "",
            cookieLifetime = 0,
            timeoutIdle = 60,
            certificates = Seq.empty,
            redirectHttp = false,
            stickySessions = false
          )
        )
      )
    ),
    targets = Some(
      Seq(
        CreateLoadBalancerRequestTargetsInner(
          `type` = CreateLoadBalancerRequestTargetsInnerEnums.Type.`server`,
          ip = None,
          labelSelector = None,
          server = Some(
            LoadBalancerTargetServer1( /* ID of one of your web servers */ 123456)
          ),
          usePrivateIp = Some(false)
        ),
        CreateLoadBalancerRequestTargetsInner(
          `type` = CreateLoadBalancerRequestTargetsInnerEnums.Type.`server`,
          ip = None,
          labelSelector = None,
          server = Some(
            LoadBalancerTargetServer1( /* ID of one of your web servers */ 123456)
          ),
          usePrivateIp = Some(false)
        ),
        CreateLoadBalancerRequestTargetsInner(
          `type` = CreateLoadBalancerRequestTargetsInnerEnums.Type.`server`,
          ip = None,
          labelSelector = None,
          server = Some(
            LoadBalancerTargetServer1( /* ID of one of your web servers */ 123456)
          ),
          usePrivateIp = Some(false)
        )
      )
    )
  )

  val webNetwork = NetworkCreateRequest(
    name = "web-private-network",
    ipRange = "10.10.0.0/16"
  )
  val webSubnet = NetworkCreateRequestSubnetsInner(
    networkZone = "eu-central",
    `type` = NetworkCreateRequestSubnetsInnerEnums.Type.`cloud`,
    ipRange = Some("10.10.0.0/24")
  )

  val attachWebLbToNetwork = AttachLoadBalancerToNetworkRequest(
    network = 123456,
    ip = Some("10.10.0.1"),
    ipRange = Some("10.10.0.0/24")
  )

  val webLoadBalancerTarget1 = CreateLoadBalancerRequestTargetsInner(
    `type` = CreateLoadBalancerRequestTargetsInnerEnums.Type.`server`,
    ip = None,
    labelSelector = None,
    server = Some(
      LoadBalancerTargetServer1( /* ID of one of your web servers */ 123456)
    ),
    usePrivateIp = Some(false)
  )

  val webLoadBalancerTarget2 = CreateLoadBalancerRequestTargetsInner(
    `type` = CreateLoadBalancerRequestTargetsInnerEnums.Type.`server`,
    ip = None,
    labelSelector = None,
    server = Some(
      LoadBalancerTargetServer1( /* ID of one of your web servers */ 123456)
    ),
    usePrivateIp = Some(false)
  )

  val webLoadBalancerTarget3 = CreateLoadBalancerRequestTargetsInner(
    `type` = CreateLoadBalancerRequestTargetsInnerEnums.Type.`server`,
    ip = None,
    labelSelector = None,
    server = Some(
      LoadBalancerTargetServer1( /* ID of one of your web servers */ 123456)
    ),
    usePrivateIp = Some(false)
  )

  val webLoadBalancerService = LoadBalancerServiceHTTPSProtocol(
    destinationPort = 80,
    healthCheck = LoadBalancerServiceHealthCheck(
      interval = 10,
      port = 80,
      protocol = LoadBalancerServiceHealthCheckEnums.Protocol.http,
      retries = 3,
      timeout = 10,
      http = Some(
        LoadBalancerServiceHealthCheckHttp(
          domain = Some("example.com"),
          path = "/",
          response = None,
          statusCodes = Some(Seq("2??", "3??")),
          tls = Some(false)
        )
      )
    ),
    listenPort = 80,
    protocol = LoadBalancerServiceHTTPSProtocolEnums.Protocol.https,
    proxyprotocol = false,
    http = LoadBalancerServiceHTTPSConfig(
      cookieName = "",
      cookieLifetime = 0,
      timeoutIdle = 60,
      certificates = Seq.empty,
      redirectHttp = false,
      stickySessions = false
    )
  )

  val webServer01 = CreateServerRequest(
    image = "ubuntu-24.04",
    name = "web-server-01",
    serverType = "cx11",
    automount = Some(true),
    firewalls = None,
    labels = Some(
      Map(
        "type" -> "web"
      )
    ),
    location = Some("nbg1"),
    networks = Some(List(123456)),
    placementGroup = None,
    publicNet = Some(
      CreateServerRequestPublicNet(
        enableIpv4 = Some(true),
        enableIpv6 = Some(false),
        ipv4 = None,
        ipv6 = None
      )
    ),
    sshKeys = Some(List("my-ssh-key")),
    startAfterCreate = Some(true),
    userData = None,
    volumes = Some(List(123456))
  )

  val webServer02 = CreateServerRequest(
    image = "ubuntu-24.04",
    name = "web-server-02",
    serverType = "cx11",
    automount = Some(true),
    firewalls = None,
    labels = Some(
      Map(
        "type" -> "web"
      )
    ),
    location = Some("nbg1"),
    networks = Some(List(123456)),
    placementGroup = None,
    publicNet = Some(
      CreateServerRequestPublicNet(
        enableIpv4 = Some(true),
        enableIpv6 = Some(false),
        ipv4 = None,
        ipv6 = None
      )
    ),
    sshKeys = Some(List("my-ssh-key")),
    startAfterCreate = Some(true),
    userData = None,
    volumes = Some(List(123456))
  )

  val webServer03 = CreateServerRequest(
    image = "ubuntu-24.04",
    name = "web-server-03",
    serverType = "cx11",
    automount = Some(true),
    firewalls = None,
    labels = Some(
      Map(
        "type" -> "web"
      )
    ),
    location = Some("nbg1"),
    networks = Some(List(123456)),
    placementGroup = None,
    publicNet = Some(
      CreateServerRequestPublicNet(
        enableIpv4 = Some(true),
        enableIpv6 = Some(false),
        ipv4 = None,
        ipv6 = None
      )
    ),
    sshKeys = Some(List("my-ssh-key")),
    startAfterCreate = Some(true),
    userData = None,
    volumes = Some(List(123456))
  )

  val webServerVolume01 = CreateVolumeRequest(
    name = "web-server-volume-01",
    size = 20,
    automount = Some(true),
    format = Some("xfs"),
    labels = Some(
      Map(
        "type" -> "web"
      )
    ),
    location = Some("nbg1"),
    server = Some( /* ID of your web server 01 */ 123456)
  )

  val webServerVolume02 = CreateVolumeRequest(
    name = "web-server-volume-02",
    size = 20,
    automount = Some(true),
    format = Some("xfs"),
    labels = Some(
      Map(
        "type" -> "web"
      )
    ),
    location = Some("nbg1"),
    server = Some( /* ID of your web server 02 */ 123456)
  )

  val webServerVolume03 = CreateVolumeRequest(
    name = "web-server-volume-03",
    size = 20,
    automount = Some(true),
    format = Some("xfs"),
    labels = Some(
      Map(
        "type" -> "web"
      )
    ),
    location = Some("nbg1"),
    server = Some( /* ID of your web server 03 */ 123456)
  )

  val mySubnet = NetworkCreateRequestSubnetsInner(
    networkZone = "eu-central",
    `type` = NetworkCreateRequestSubnetsInnerEnums.Type.vswitch, // Link to Dedicated world
    ipRange = Some("10.0.1.0/24"),
    vswitchId = Some(12345L) // Your ID from Robot
  )

  val request = NetworkCreateRequest(
    name = "hybrid-network",
    ipRange = "10.0.0.0/16",
    exposeRoutesToVswitch = Some(true), // Allow dedicated to see cloud routes
    subnets = Some(Seq(mySubnet))
  )
  val privateNetworkSubnetRange = "10.10.0.0/16"

  val sshSubnetRange = "10.10.2.0/24"

  val apiSubnetRange = "10.10.200.0/24"

  val clusterCidr = "10.244.0.0/16"
  val serviceCidr = "10.43.0.0/16"
  val clusterDns = "10.43.0.10"

  val firewallRules = List(
    Rule(
      direction = RuleEnums.Direction.in,
      protocol = RuleEnums.Protocol.tcp,
      port = Some("22"),
      sourceIps = Some(List("10.10.10.0/24")),
      description = Some("Allow SSH from private network")
    ),
    Rule(
      direction = RuleEnums.Direction.in,
      protocol = RuleEnums.Protocol.tcp,
      port = Some("443"),
      sourceIps = Some(List("10.10.2.0/24")),
      description = Some("Allow HTTPS from VPN network")
    ),
    Rule(
      direction = RuleEnums.Direction.in,
      protocol = RuleEnums.Protocol.icmp,
      sourceIps = Some(List("10.10.10.0/24")),
      description = Some("Allow ICMP from private network")
    ),
    Rule(
      description = Some("Node port range TCP"),
      direction = RuleEnums.Direction.in,
      protocol = RuleEnums.Protocol.tcp,
      port = Some("30000-32767"),
      sourceIps = Some(List("0.0.0.0/0", "::/0"))
    ),
    Rule(
      description = Some("Node port range UDP"),
      direction = RuleEnums.Direction.in,
      protocol = RuleEnums.Protocol.udp,
      port = Some("30000-32767"),
      sourceIps = Some(List("0.0.0.0/0", "::/0"))
    ),
    Rule(
      description = Some("Allow Kubernetes API access to allowed networks"),
      direction = RuleEnums.Direction.in,
      protocol = RuleEnums.Protocol.tcp,
      port = Some("6443"),
      sourceIps = Some(List("10.10.2.0/24", "192.168.6.0/24"))
    ),
    Rule(
      description = Some("Allow all TCP traffic between nodes on the private network"),
      direction = RuleEnums.Direction.in,
      protocol = RuleEnums.Protocol.tcp,
      port = None,
      sourceIps = Some(List("10.10.10.0/24"))
    ),
    Rule(
      description = Some("Allow all UDP traffic between nodes on the private network"),
      direction = RuleEnums.Direction.in,
      protocol = RuleEnums.Protocol.udp,
      port = None,
      sourceIps = Some(List("10.10.200.0/24"))
    ),
    Rule(
      description = Some("Allow port 6443 (Kubernetes API server) between masters"),
      direction = RuleEnums.Direction.in,
      protocol = RuleEnums.Protocol.tcp,
      port = Some("6443"),
      sourceIps = Some(List("0.0.0.0/0", "::/0"))
    ),
    Rule(
      description = Some("Allow wireguard traffic (Cilium)"),
      direction = RuleEnums.Direction.in,
      protocol = RuleEnums.Protocol.tcp,
      port = Some("51820"),
      sourceIps = Some(List("0.0.0.0/0", "::/0"))
    ),
    Rule(
      description = Some("Allow etcd traffic between masters"),
      direction = RuleEnums.Direction.in,
      protocol = RuleEnums.Protocol.tcp,
      port = Some("2379"),
      sourceIps = Some(List("10.10.89.0/24"))
    ),
    Rule(
      description = Some("Allow etcd traffic between masters"),
      direction = RuleEnums.Direction.in,
      protocol = RuleEnums.Protocol.tcp,
      port = Some("2380"),
      sourceIps = Some(List("10.10.89.0/24"))
    ),
    Rule(
      description = Some("Allow traffic between nodes for peer-to-peer image distribution"),
      direction = RuleEnums.Direction.in,
      protocol = RuleEnums.Protocol.tcp,
      port = Some("5001"),
      sourceIps = Some(List("0.0.0.0/0", "::/0"))
    )
  )

  // DNS Zones -----------------------------------------------------------

  val exampleRrsetA = CreateZoneRequestRrsetsInner(
    name = "www",
    `type` = CreateZoneRequestRrsetsInnerEnums.Type.A,
    records = Seq(
      Record(value = "203.0.113.1", comment = Some("primary web server")),
      Record(value = "203.0.113.2", comment = None)
    ),
    ttl = Some(3600),
    labels = None
  )

  val exampleApexRrset = CreateZoneRequestRrsetsInner(
    name = "@",
    `type` = CreateZoneRequestRrsetsInnerEnums.Type.A,
    records = Seq(Record(value = "203.0.113.1", comment = None)),
    ttl = None,
    labels = None
  )

  val createPrimaryZoneRequest = CreateZoneRequest(
    name = "example.com",
    mode = CreateZoneRequestEnums.Mode.primary,
    ttl = Some(3600),
    labels = Some(Map("environment" -> "production")),
    primaryNameservers = None,
    rrsets = Some(Seq(exampleApexRrset, exampleRrsetA)),
    zonefile = None
  )

  val secondaryZonePrimaryNameserver = PrimaryZoneAllOfPrimaryNameserversInner(
    address = "203.0.113.53",
    port = Some(53),
    tsigKey = None,
    tsigAlgorithm = None
  )

  val createSecondaryZoneRequest = CreateZoneRequest(
    name = "secondary-example.com",
    mode = CreateZoneRequestEnums.Mode.secondary,
    ttl = None,
    labels = Some(Map("environment" -> "production")),
    primaryNameservers = Some(Seq(secondaryZonePrimaryNameserver)),
    rrsets = None,
    zonefile = None
  )

  val changeZonePrimaryNameserversRequest = ChangeZonePrimaryNameserversRequest(
    primaryNameservers = Seq(secondaryZonePrimaryNameserver)
  )

  val changeZoneTtlRequest = ChangeZoneTtlRequest(ttl = 7200)

  val changeZoneRrsetTtlRequest = ChangeZoneRrsetTtlRequest(ttl = Some(1800))

  // Update requests -------------------------------------------------------
  // Update*Request bodies only ever set `name`/`labels` (or similarly narrow
  // fields): fields left as None are left unchanged server-side, but any
  // `labels` map you do send replaces the existing one entirely rather than
  // merging into it.

  val updateServerRequest = UpdateServerRequest(
    name = Some("renamed-server"),
    labels = Some(Map("environment" -> "production", "role" -> "web"))
  )

  val updateSshKeyRequest = UpdateSshKeyRequest(
    name = Some("renamed-ssh-key"),
    labels = None
  )

  val updateVolumeRequest = UpdateVolumeRequest(
    name = Some("renamed-volume"),
    labels = None
  )

  val updateFirewallRequest = UpdateFirewallRequest(
    name = Some("renamed-firewall"),
    labels = Some(Map("environment" -> "production"))
  )

  val updatePlacementGroupRequest = UpdatePlacementGroupRequest(
    name = Some("renamed-placement-group"),
    labels = None
  )

  val updateCertificateRequest = UpdateCertificateRequest(
    name = Some("renamed-certificate"),
    labels = None
  )

  val updateImageRequest = UpdateImageRequest(
    description = Some("Golden image for web servers"),
    `type` = Some(UpdateImageRequestEnums.Type.snapshot),
    labels = Some(Map("environment" -> "production"))
  )

  // Change requests ---------------------------------------------------------

  val changeServerTypeRequest = ChangeServerTypeRequest(
    upgradeDisk = false, // keep upgradeDisk = false to allow downgrading later
    serverType = "cx33"
  )

  val changeServerDnsPtrRequest = ServerChangeDnsPtrRequest(
    ip = "203.0.113.1",
    dnsPtr = Some("server.example.com")
  )

  val changeServerAliasIpsRequest = ChangeServerAliasIpsRequest(
    network = 123456,
    aliasIps = Seq("10.0.1.20", "10.0.1.21")
  )

  val changeNetworkIpRangeRequest = ChangeIPRangeRequest(
    ipRange = "10.0.0.0/16"
  )

  val changeLoadBalancerAlgorithmRequest = LoadBalancerAlgorithm(
    `type` = LoadBalancerAlgorithmEnums.Type.least_connections
  )

  val changeLoadbalancerDnsPtrRequest = ChangeLoadbalancerDnsPtrRequest(
    ip = "203.0.113.10",
    dnsPtr = Some("lb.example.com")
  )

  val changeLoadBalancerTypeRequest = ChangeTypeRequest(
    loadBalancerType = "lb21"
  )

}
