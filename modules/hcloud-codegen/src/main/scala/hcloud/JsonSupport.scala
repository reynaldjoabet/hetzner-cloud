/** Hetzner Cloud API # Overview This is the official documentation for the Hetzner Cloud API. ## Introduction The
  * Hetzner Cloud API operates over HTTPS and uses JSON as its data format. The API is a RESTful API and utilizes HTTP
  * methods and HTTP status codes to specify requests and responses. As an alternative to working directly with our API
  * you may also consider to use: - Our CLI program [hcloud](https://github.com/hetznercloud/cli) - Our [library for
  * Go](https://github.com/hetznercloud/hcloud-go) - Our [library for
  * Python](https://github.com/hetznercloud/hcloud-python) You can find even more libraries, tools and integrations on
  * our [Awesome List on GitHub](https://github.com/hetznercloud/awesome-hcloud). ## Getting Started To get started
  * using the API you first need an API token. Sign in into the [Hetzner Console](https://console.hetzner.com/) choose a
  * Project, go to `Security` → `API Tokens`, and generate a new token. Make sure to copy the token because it won’t be
  * shown to you again. A token is bound to a Project, to interact with the API of another Project you have to create a
  * new token inside the Project. Let’s say your new token is
  * `LRK9DAWQ1ZAEFSrCNEEzLCUwhYX1U3g7wMg4dTlkkDC96fyDuyJ39nVbVjCKSDfj`. You’re now ready to do your first request
  * against the API. To get a list of all Servers in your Project, issue the example request on the right side using
  * [curl](https://curl.se/). Make sure to replace the token in the example command with the token you have just
  * created. Since your Project probably does not contain any Servers yet, the example response will look like the
  * response on the right side. We will almost always provide a resource root like `servers` inside the example
  * response. A response can also contain a `meta` object with information like [Pagination](#description/pagination).
  * **Example Request** ```shell curl -H \"Authorization: Bearer LRK9DAWQ1ZAEFSrCNEEzLCUwhYX1U3g7wMg4dTlkkDC96fyDuyJ39nVbVjCKSDfj\" \\   https://api.hetzner.cloud/v1/servers ```
  * **Example Response** ```json {   \"servers\": [],   \"meta\": {     \"pagination\": {       \"page\": 1,       \"per_page\": 25,       \"previous_page\": null,       \"next_page\": null,       \"last_page\": 1,       \"total_entries\": 0     }   } } ```
  * ## Authentication All requests to the Hetzner Cloud API must be authenticated via a API token. Include your secret
  * API token in every request you send to the API with the `Authorization` HTTP header. To create a new API token for
  * your Project, switch into the [Hetzner Console](https://console.hetzner.com/) choose a Project, go to `Security` →
  * `API Tokens`, and generate a new token. **Example Authorization header** ```http Authorization: Bearer LRK9DAWQ1ZAEFSrCNEEzLCUwhYX1U3g7wMg4dTlkkDC96fyDuyJ39nVbVjCKSDfj ```
  * ## Query Parameters The API makes use of query parameters to sort and filter responses. The parameter names and
  * values must be URI encoded according to [RFC2396](https://datatracker.ietf.org/doc/html/rfc2396). Query parameters
  * of type `array` can be used multiple times: **Example query parameters for pagination** ``` https://api.hetzner.cloud/v1/certificates?page=1&page_size=12 ```
  * **Example use of multiple values for a parameter** ``` https://api.hetzner.cloud/v1/certificates?type=uploaded&type=managed ```
  * **Example use of an encoded parameter** ``` https://api.hetzner.cloud/v1/certificates?label_selector=key%3Dvalue ```
  * ## Errors Errors are indicated by HTTP status codes. Further, the response of the request which generated the error
  * contains an error code, an error message, and, optionally, error details. The schema of the error details object
  * depends on the error code. The error response contains the following keys: | Keys | Meaning | | --------- |
  * --------------------------------------------------------------------- | | `code` | Short string indicating the type
  * of error (machine-parsable) | | `message` | Textual description on what has gone wrong | | `details` | An object
  * providing for details on the error (schema depends on code) | **Example response** ```json {   \"error\": {     \"code\": \"invalid_input\",     \"message\": \"invalid input in field 'broken_field': is too long\",     \"details\": {       \"fields\": [         {           \"name\": \"broken_field\",           \"messages\": [\"is too long\"]         }       ]     }   } } ```
  * ### Error Codes | Status | Code | Description | | --- | --- | --- | | `400` | `json_error` | Invalid JSON input in
  * your request. | | `401` | `unauthorized` | Request was made with an invalid or unknown token. | | `403` |
  * `forbidden` | Insufficient permissions for this request. | | `403` | `maintenance` | Cannot perform operation due to
  * maintenance. | | `403` | `resource_limit_exceeded` | Error when exceeding the maximum quantity of a resource for an
  * account. | | `404` | `not_found` | Entity not found. | | `405` | `method_not_allowed` | The request method is not
  * allowed | | `409` | `uniqueness_error` | One or more of the objects fields must be unique. | | `409` | `conflict` |
  * The resource has changed during the request, please retry. | | `410` | `deprecated_api_endpoint` | The API endpoint
  * functionality was removed. | | `412` | `resource_unavailable` | The requested resource is currently unavailable
  * (e.g. not available for order). | | `422` | `invalid_input` | Error while parsing or processing the input. | | `422` |
  * `service_error` | Error within a service. | | `422` | `unsupported_error` | The corresponding resource does not
  * support the Action. | | `423` | `locked` | The item you are trying to access is locked (there is already an Action
  * running). | | `423` | `protected` | The Action you are trying to start is protected for this resource. | | `429` |
  * `rate_limit_exceeded` | Error when sending too many requests. | | `500` | `server_error` | Error within the API
  * backend. | | `502` | `bad_gateway` | The request could not be answered by the API backend, please retry. | | `503` |
  * `unavailable` | A service or product is currently not available. | | `504` | `timeout` | The request could not be
  * answered in time, please retry. | **invalid_input** ```json {   \"error\": {     \"code\": \"invalid_input\",     \"message\": \"invalid input in field 'broken_field': is too long\",     \"details\": {       \"fields\": [         {           \"name\": \"broken_field\",           \"messages\": [\"is too long\"]         }       ]     }   } } ```
  * **uniqueness_error** ```json {   \"error\": {     \"code\": \"uniqueness_error\",     \"message\": \"SSH key with the same fingerprint already exists\",     \"details\": {       \"fields\": [         {           \"name\": \"public_key\"         }       ]     }   } } ```
  * **resource_limit_exceeded** ```json {   \"error\": {     \"code\": \"resource_limit_exceeded\",     \"message\": \"project limit exceeded\",     \"details\": {       \"limits\": [         {           \"name\": \"project_limit\"         }       ]     }   } } ```
  * **deprecated_api_endpoint** ```json {   \"error\": {     \"code\": \"deprecated_api_endpoint\",     \"message\": \"API functionality was removed\",     \"details\": {       \"announcement\": \"https://docs.hetzner.cloud/changelog#2023-07-20-foo-endpoint-is-deprecated\"     }   } } ```
  * ## Actions Actions represent asynchronous tasks within the API, targeting one or more resources. Triggering changes
  * in the API may return a `running` action. An action should be waited upon, until it reaches either the `success` or
  * `error` state. Avoid polling the action's state too frequently to reduce the risk of exhausting your API requests
  * and hitting the [rate limit](#description/rate-limiting). If an action fails, it will contain details about the
  * underlying error. Once the asynchronous tasks have completed and the targeted resources are in a consistent state,
  * the action is marked as succeeded. In some cases, you may trigger multiple changes at once, and only wait for the
  * returned actions at a later stage. ## Labels Labels are `key/value` pairs that can be attached to all resources.
  * Valid label keys have two segments: an optional prefix and name, separated by a slash (`/`). The name segment is
  * required and must be a string of 63 characters or less, beginning and ending with an alphanumeric character
  * (`[a-z0-9A-Z]`) with dashes (`-`), underscores (`_`), dots (`.`), and alphanumerics between. The prefix is optional.
  * If specified, the prefix must be a DNS subdomain: a series of DNS labels separated by dots (`.`), not longer than
  * 253 characters in total, followed by a slash (`/`). Valid label values must be a string of 63 characters or less and
  * must be empty or begin and end with an alphanumeric character (`[a-z0-9A-Z]`) with dashes (`-`), underscores (`_`),
  * dots (`.`), and alphanumerics between. The `hetzner.cloud/` prefix is reserved and cannot be used. **Example
  * Labels** ```json {   \"labels\": {     \"environment\": \"development\",     \"service\": \"backend\",     \"example.com/my\": \"label\",     \"just-a-key\": \"\"   } } ```
  * ## Label Selector For resources with labels, you can filter resources by their labels using the label selector query
  * language. | Expression | Meaning | | -------------------- | ---------------------------------------------------- | |
  * `k==v` / `k=v` | Value of key `k` does equal value `v` | | `k!=v` | Value of key `k` does not equal value `v` | |
  * `k` | Key `k` is present | | `!k` | Key `k` is not present | | `k in (v1,v2,v3)` | Value of key `k` is `v1`, `v2`,
  * or `v3` | | `k notin (v1,v2,v3)` | Value of key `k` is neither `v1`, nor `v2`, nor `v3` | | `k1==v,!k2` | Value of
  * key `k1` is `v` and key `k2` is not present | ### Examples - Returns all resources that have a `env=production`
  * label and that don't have a `type=database` label: `env=production,type!=database` - Returns all resources that have
  * a `env=testing` or `env=staging` label: `env in (testing,staging)` - Returns all resources that don't have a `type`
  * label: `!type` ## Pagination Responses which return multiple items support pagination. If they do support
  * pagination, it can be controlled with following query string parameters: - A `page` parameter specifies the page to
  * fetch. The number of the first page is 1. For invalid values, page 1 is fetched. - A `per_page` parameter specifies
  * the number of items returned per page. The default value is 25 and the maximum is 50, unless otherwise specified in
  * the documentation. For invalid values, the default is used. Responses contain a `Link` header with pagination
  * information. This header is deprecated and will be removed in the future as [announced in the
  * changelog](https://docs.hetzner.cloud/changelog#2026-10-12-link-header-deprecation). Additionally, if the response
  * body is JSON and the root object is an object, that object has a `pagination` object inside the `meta` object with
  * pagination information: **Example Pagination** ```json {     \"servers\": [...],     \"meta\": {         \"pagination\": {             \"page\": 2,             \"per_page\": 25,             \"previous_page\": 1,             \"next_page\": 3,             \"last_page\": 4,             \"total_entries\": 100         }     } } ```
  * The keys `previous_page`, `next_page`, `last_page`, and `total_entries` may be `null` when on the first page, last
  * page, or when the total number of entries is unknown. **Example Pagination Link header** ```http Link: <https://api.hetzner.cloud/v1/actions?page=2&per_page=5>; rel=\"prev\",       <https://api.hetzner.cloud/v1/actions?page=4&per_page=5>; rel=\"next\",       <https://api.hetzner.cloud/v1/actions?page=6&per_page=5>; rel=\"last\" ```
  * Line breaks have been added for display purposes only and responses may only contain some of the above `rel` values.
  * ## Rate Limiting All requests, whether they are authenticated or not, are subject to rate limiting. If you have
  * reached your limit, your requests will be handled with a `429 Too Many Requests` error. Burst requests are allowed.
  * Responses contain several headers which provide information about your current rate limit status. - The
  * `RateLimit-Limit` header contains the total number of requests you can perform per hour. - The `RateLimit-Remaining`
  * header contains the number of requests remaining in the current rate limit time frame. - The `RateLimit-Reset`
  * header contains a UNIX timestamp of the point in time when your rate limit will have recovered, and you will have
  * the full number of requests available again. The default limit is 3600 requests per hour and per Project. The number
  * of remaining requests increases gradually. For example, when your limit is 3600 requests per hour, the number of
  * remaining requests will increase by 1 every second. ## Server Metadata Your Server can discover metadata about
  * itself by doing a HTTP request to specific URLs. The following data is available: | Data | Format | Contents | |
  * ----------------- | ------ | ------------------------------------------------------------ | | hostname | text | Name
  * of the Server as set in the api | | instance-id | number | ID of the server | | public-ipv4 | text | Primary public
  * IPv4 address | | private-networks | yaml | Details about the private networks the Server is attached to | |
  * availability-zone | text | Name of the availability zone that Server runs in | | region | text | Network zone, e.g.
  * eu-central | **Example: Summary** ```shell $ curl http://169.254.169.254/hetzner/v1/metadata ``` ```yaml availability-zone: hel1-dc2 hostname: my-server instance-id: 42 public-ipv4: 1.2.3.4 region: eu-central ```
  * **Example: Hostname** ```shell $ curl http://169.254.169.254/hetzner/v1/metadata/hostname my-server ``` **Example:
  * Instance ID** ```shell $ curl http://169.254.169.254/hetzner/v1/metadata/instance-id 42 ``` **Example: Public IPv4** ```shell $ curl http://169.254.169.254/hetzner/v1/metadata/public-ipv4 1.2.3.4 ```
  * **Example: Private Networks** ```shell $ curl http://169.254.169.254/hetzner/v1/metadata/private-networks ``` ```yaml - ip: 10.0.0.2   alias_ips: [10.0.0.3, 10.0.0.4]   interface_num: 1   mac_address: 86:00:00:2a:7d:e0   network_id: 1234   network_name: nw-test1   network: 10.0.0.0/8   subnet: 10.0.0.0/24   gateway: 10.0.0.1 - ip: 192.168.0.2   alias_ips: []   interface_num: 2   mac_address: 86:00:00:2a:7d:e1   network_id: 4321   network_name: nw-test2   network: 192.168.0.0/16   subnet: 192.168.0.0/24   gateway: 192.168.0.1 ```
  * **Example: Availability Zone** ```shell $ curl http://169.254.169.254/hetzner/v1/metadata/availability-zone hel1-dc2 ```
  * **Example: Region** ```shell $ curl http://169.254.169.254/hetzner/v1/metadata/region eu-central ``` ## Sorting Some
  * responses which return multiple items support sorting. If they do support sorting the documentation states which
  * fields can be used for sorting. You specify sorting with the `sort` query string parameter. You can sort by multiple
  * fields. You can set the sort direction by appending `:asc` or `:desc` to the field name. By default, ascending
  * sorting is used. **Example: Sorting** ``` https://api.hetzner.cloud/v1/actions?sort=status https://api.hetzner.cloud/v1/actions?sort=status:asc https://api.hetzner.cloud/v1/actions?sort=status:desc https://api.hetzner.cloud/v1/actions?sort=status:asc&sort=command:desc ```
  * Sorting parameters are applied in the order they are provided. Invalid sorting parameters (e.g. providing contrary
  * sorting orders like `sort=status:asc&sort=status:desc`) are ignored. ## Deprecation Notices You can find all
  * announced deprecations in our [Changelog](/changelog).
  *
  * The version of the OpenAPI document: 1.0.0
  *
  * NOTE: This class is auto generated by OpenAPI Generator (https://openapi-generator.tech).
  * https://openapi-generator.tech Do not edit the class manually.
  */
package hcloud

import hcloud.models.*
import java.time.*
import com.github.plokhotnyuk.jsoniter_scala.macros.*
import com.github.plokhotnyuk.jsoniter_scala.core.*
import com.github.plokhotnyuk.jsoniter_scala.circe.JsoniterScalaCodec.*

object JsonSupport extends AdditionalTypeSerializers:
  // None is written as null and an empty collection as [] or {}, except for optional
  // fields: their default is None and transientDefault (on by default) still leaves them
  // out. So a required field is always sent: a nullable one as "field": null, an empty
  // array as "field": [], as the spec requires.
  inline given CodecMakerConfig =
    CodecMakerConfig.withAllowRecursiveTypes(true).withTransientNone(false).withTransientEmpty(false)

  inline def deriveJsonCodec[A](using inline config: CodecMakerConfig): JsonValueCodec[A] =
    JsonCodecMaker.make(config)

  /** A codec of numbers that are JSON strings (`type: string, format: decimal`). */
  inline def deriveStringNumbersCodec[A]: JsonValueCodec[A] =
    JsonCodecMaker.make(CodecMakerConfig.withIsStringified(true))

  given loadBalancerServiceCodec: JsonValueCodec[LoadBalancerService] = ObjectUnionCodec[LoadBalancerService](
    discriminators = Seq(
      ObjectUnionCodec.Discriminator(
        "protocol",
        Map(
          "tcp" -> "LoadBalancerServiceTCP",
          "http" -> "LoadBalancerServiceHTTPProtocol",
          "https" -> "LoadBalancerServiceHTTPSProtocol",
          "LoadBalancerServiceTCP" -> "LoadBalancerServiceTCP",
          "LoadBalancerServiceHTTPProtocol" -> "LoadBalancerServiceHTTPProtocol",
          "LoadBalancerServiceHTTPSProtocol" -> "LoadBalancerServiceHTTPSProtocol"
        )
      )
    ),
    objects = Seq(
      ObjectUnionCodec.objectOf[LoadBalancerServiceTCP](
        "LoadBalancerServiceTCP",
        loadBalancerServiceTCPCodec,
        required = Seq("destination_port", "health_check", "listen_port", "protocol", "proxyprotocol"),
        optional = Seq()
      ),
      ObjectUnionCodec.objectOf[LoadBalancerServiceHTTPProtocol](
        "LoadBalancerServiceHTTPProtocol",
        loadBalancerServiceHTTPProtocolCodec,
        required = Seq("destination_port", "health_check", "listen_port", "protocol", "proxyprotocol", "http"),
        optional = Seq()
      ),
      ObjectUnionCodec.objectOf[LoadBalancerServiceHTTPSProtocol](
        "LoadBalancerServiceHTTPSProtocol",
        loadBalancerServiceHTTPSProtocolCodec,
        required = Seq("destination_port", "health_check", "listen_port", "protocol", "proxyprotocol", "http"),
        optional = Seq()
      )
    ),
    values = Seq()
  )
  given loadBalancerTargetCodec: JsonValueCodec[LoadBalancerTarget] = ObjectUnionCodec[LoadBalancerTarget](
    discriminators = Seq(
      ObjectUnionCodec.Discriminator(
        "type",
        Map(
          "server" -> "LoadBalancerTargetTypeServer",
          "label_selector" -> "LoadBalancerTargetTypeLabelSelector",
          "ip" -> "LoadBalancerTargetTypeIP",
          "LoadBalancerTargetTypeServer" -> "LoadBalancerTargetTypeServer",
          "LoadBalancerTargetTypeLabelSelector" -> "LoadBalancerTargetTypeLabelSelector",
          "LoadBalancerTargetTypeIP" -> "LoadBalancerTargetTypeIP"
        )
      )
    ),
    objects = Seq(
      ObjectUnionCodec.objectOf[LoadBalancerTargetTypeServer](
        "LoadBalancerTargetTypeServer",
        loadBalancerTargetTypeServerCodec,
        required = Seq("type", "health_status", "server", "use_private_ip"),
        optional = Seq()
      ),
      ObjectUnionCodec.objectOf[LoadBalancerTargetTypeLabelSelector](
        "LoadBalancerTargetTypeLabelSelector",
        loadBalancerTargetTypeLabelSelectorCodec,
        required = Seq("type", "label_selector", "targets", "use_private_ip"),
        optional = Seq()
      ),
      ObjectUnionCodec.objectOf[LoadBalancerTargetTypeIP](
        "LoadBalancerTargetTypeIP",
        loadBalancerTargetTypeIPCodec,
        required = Seq("type", "health_status", "ip"),
        optional = Seq()
      )
    ),
    values = Seq()
  )
  given longOrStringCodec: JsonValueCodec[Long | String] =
    PrimitiveUnionCodec[Long | String](PrimitiveUnionCodec.long, PrimitiveUnionCodec.string)
  given zoneCodec: JsonValueCodec[Zone] = ObjectUnionCodec[Zone](
    discriminators = Seq(
      ObjectUnionCodec.Discriminator(
        "mode",
        Map(
          "primary" -> "PrimaryZone",
          "secondary" -> "SecondaryZone",
          "Primary_Zone" -> "PrimaryZone",
          "Secondary_Zone" -> "SecondaryZone"
        )
      )
    ),
    objects = Seq(
      ObjectUnionCodec.objectOf[PrimaryZone](
        "PrimaryZone",
        primaryZoneCodec,
        required = Seq(
          "authoritative_nameservers",
          "created",
          "id",
          "labels",
          "name",
          "protection",
          "record_count",
          "registrar",
          "status",
          "ttl",
          "mode"
        ),
        optional = Seq("primary_nameservers")
      ),
      ObjectUnionCodec.objectOf[SecondaryZone](
        "SecondaryZone",
        secondaryZoneCodec,
        required = Seq(
          "authoritative_nameservers",
          "created",
          "id",
          "labels",
          "name",
          "protection",
          "record_count",
          "registrar",
          "status",
          "ttl",
          "mode"
        ),
        optional = Seq("primary_nameservers")
      )
    ),
    values = Seq()
  )
  given changeProtectionRequestCodec: JsonValueCodec[ChangeProtectionRequest] = deriveJsonCodec
  given primaryIPUpdateRequestCodec: JsonValueCodec[PrimaryIPUpdateRequest] = deriveJsonCodec
  given updateServerRequestCodec: JsonValueCodec[UpdateServerRequest] = deriveJsonCodec
  given removeTargetRequestCodec: JsonValueCodec[RemoveTargetRequest] = deriveJsonCodec
  given primaryIPsResponseCodec: JsonValueCodec[PrimaryIPsResponse] = deriveJsonCodec
  given listZoneRrsets200ResponseCodec: JsonValueCodec[ListZoneRrsets200Response] = deriveJsonCodec
  given attachToNetworkRequestCodec: JsonValueCodec[AttachToNetworkRequest] = deriveJsonCodec
  given primaryIPCreateRequestCodec: JsonValueCodec[PrimaryIPCreateRequest] = deriveJsonCodec
  given loadBalancerServiceTCPCodec: JsonValueCodec[LoadBalancerServiceTCP] = deriveJsonCodec
  given loadBalancerServiceHTTPSProtocolCodec: JsonValueCodec[LoadBalancerServiceHTTPSProtocol] = deriveJsonCodec
  given updatePlacementGroupRequestCodec: JsonValueCodec[UpdatePlacementGroupRequest] = deriveJsonCodec
  given primaryIPActionsAssignRequestCodec: JsonValueCodec[PrimaryIPActionsAssignRequest] = deriveJsonCodec
  given deleteRouteRequestCodec: JsonValueCodec[DeleteRouteRequest] = deriveJsonCodec
  given loadBalancerTargetTypeServerCodec: JsonValueCodec[LoadBalancerTargetTypeServer] = deriveJsonCodec
  given addToPlacementGroupRequestCodec: JsonValueCodec[AddToPlacementGroupRequest] = deriveJsonCodec
  given updateVolumeRequestCodec: JsonValueCodec[UpdateVolumeRequest] = deriveJsonCodec
  given primaryIPActionsChangeDNSPtrRequestCodec: JsonValueCodec[PrimaryIPActionsChangeDNSPtrRequest] = deriveJsonCodec
  given importZoneZonefileRequestCodec: JsonValueCodec[ImportZoneZonefileRequest] = deriveJsonCodec
  given createZoneRequestCodec: JsonValueCodec[CreateZoneRequest] = deriveJsonCodec
  given enableServerRescueRequestCodec: JsonValueCodec[EnableServerRescueRequest] = deriveJsonCodec
  given getDatacenter200ResponseCodec: JsonValueCodec[GetDatacenter200Response] = deriveJsonCodec
  given rRSetProtectionCodec: JsonValueCodec[RRSetProtection] = deriveJsonCodec
  given resizeVolumeRequestCodec: JsonValueCodec[ResizeVolumeRequest] = deriveJsonCodec
  given listZones200ResponseCodec: JsonValueCodec[ListZones200Response] = deriveJsonCodec
  given getServerType200ResponseCodec: JsonValueCodec[GetServerType200Response] = deriveJsonCodec
  given detachLoadBalancerFromNetworkRequestCodec: JsonValueCodec[DetachLoadBalancerFromNetworkRequest] =
    deriveJsonCodec
  given attachLoadBalancerToNetworkRequestCodec: JsonValueCodec[AttachLoadBalancerToNetworkRequest] = deriveJsonCodec
  given enableServerRescue201ResponseCodec: JsonValueCodec[EnableServerRescue201Response] = deriveJsonCodec
  given zoneUpdateRequestCodec: JsonValueCodec[ZoneUpdateRequest] = deriveJsonCodec
  given serverChangeDnsPtrRequestCodec: JsonValueCodec[ServerChangeDnsPtrRequest] = deriveJsonCodec
  given createPlacementGroupResponseCodec: JsonValueCodec[CreatePlacementGroupResponse] = deriveJsonCodec
  given createCertificateRequestCodec: JsonValueCodec[CreateCertificateRequest] = deriveJsonCodec
  given updateZoneRrsetRequestCodec: JsonValueCodec[UpdateZoneRrsetRequest] = deriveJsonCodec
  given getLoadBalancerMetrics200ResponseCodec: JsonValueCodec[GetLoadBalancerMetrics200Response] = deriveJsonCodec
  given getZoneZonefile200ResponseCodec: JsonValueCodec[GetZoneZonefile200Response] = deriveJsonCodec
  given attachServerIsoRequestCodec: JsonValueCodec[AttachServerIsoRequest] = deriveJsonCodec
  given changeZoneRrsetTtlRequestCodec: JsonValueCodec[ChangeZoneRrsetTtlRequest] = deriveJsonCodec
  given changeServerAliasIpsRequestCodec: JsonValueCodec[ChangeServerAliasIpsRequest] = deriveJsonCodec
  given floatingIPActionsAssignRequestCodec: JsonValueCodec[FloatingIPActionsAssignRequest] = deriveJsonCodec
  given getZoneRrset200ResponseCodec: JsonValueCodec[GetZoneRrset200Response] = deriveJsonCodec
  given createVolume201ResponseCodec: JsonValueCodec[CreateVolume201Response] = deriveJsonCodec
  given listSshKeys200ResponseCodec: JsonValueCodec[ListSshKeys200Response] = deriveJsonCodec
  given updateLoadBalancerRequestCodec: JsonValueCodec[UpdateLoadBalancerRequest] = deriveJsonCodec
  given changeVolumeProtectionRequestCodec: JsonValueCodec[ChangeVolumeProtectionRequest] = deriveJsonCodec
  given createZone201ResponseCodec: JsonValueCodec[CreateZone201Response] = deriveJsonCodec
  given createFloatingIp201ResponseCodec: JsonValueCodec[CreateFloatingIp201Response] = deriveJsonCodec
  given createSshKey201ResponseCodec: JsonValueCodec[CreateSshKey201Response] = deriveJsonCodec
  given listVolumes200ResponseCodec: JsonValueCodec[ListVolumes200Response] = deriveJsonCodec
  given getZone200ResponseCodec: JsonValueCodec[GetZone200Response] = deriveJsonCodec
  given primaryIPResponseCodec: JsonValueCodec[PrimaryIPResponse] = deriveJsonCodec
  given createVolumeRequestCodec: JsonValueCodec[CreateVolumeRequest] = deriveJsonCodec
  given removeZoneRrsetRecordsRequestCodec: JsonValueCodec[RemoveZoneRrsetRecordsRequest] = deriveJsonCodec
  given floatingIPCreateRequestCodec: JsonValueCodec[FloatingIPCreateRequest] = deriveJsonCodec
  given loadBalancerTargetTypeIPCodec: JsonValueCodec[LoadBalancerTargetTypeIP] = deriveJsonCodec
  given networkUpdateRequestCodec: JsonValueCodec[NetworkUpdateRequest] = deriveJsonCodec
  given listServerTypes200ResponseCodec: JsonValueCodec[ListServerTypes200Response] = deriveJsonCodec
  given getIso200ResponseCodec: JsonValueCodec[GetIso200Response] = deriveJsonCodec
  given updateImageRequestCodec: JsonValueCodec[UpdateImageRequest] = deriveJsonCodec
  given changeZoneProtectionRequestCodec: JsonValueCodec[ChangeZoneProtectionRequest] = deriveJsonCodec
  given setZoneRrsetRecordsRequestCodec: JsonValueCodec[SetZoneRrsetRecordsRequest] = deriveJsonCodec
  given rebuildServer201ResponseCodec: JsonValueCodec[RebuildServer201Response] = deriveJsonCodec
  given getLocation200ResponseCodec: JsonValueCodec[GetLocation200Response] = deriveJsonCodec
  given actionListResponseWithMetaCodec: JsonValueCodec[ActionListResponseWithMeta] = deriveJsonCodec
  given changeLoadbalancerDnsPtrRequestCodec: JsonValueCodec[ChangeLoadbalancerDnsPtrRequest] = deriveJsonCodec
  given listNetworkMembers200ResponseCodec: JsonValueCodec[ListNetworkMembers200Response] = deriveJsonCodec
  given changeIPRangeRequestCodec: JsonValueCodec[ChangeIPRangeRequest] = deriveJsonCodec
  given getLoadBalancer200ResponseCodec: JsonValueCodec[GetLoadBalancer200Response] = deriveJsonCodec
  given createServerImage201ResponseCodec: JsonValueCodec[CreateServerImage201Response] = deriveJsonCodec
  given actionResponseCodec: JsonValueCodec[ActionResponse] = deriveJsonCodec
  given changeServerProtectionRequestCodec: JsonValueCodec[ChangeServerProtectionRequest] = deriveJsonCodec
  given createLoadBalancer201ResponseCodec: JsonValueCodec[CreateLoadBalancer201Response] = deriveJsonCodec
  given createZoneRrset201ResponseCodec: JsonValueCodec[CreateZoneRrset201Response] = deriveJsonCodec
  given networkCreateRequestCodec: JsonValueCodec[NetworkCreateRequest] = deriveJsonCodec
  given updateZoneRrsetRecordsRequestCodec: JsonValueCodec[UpdateZoneRrsetRecordsRequest] = deriveJsonCodec
  given placementGroupResponseCodec: JsonValueCodec[PlacementGroupResponse] = deriveJsonCodec
  given loadBalancerServiceHTTPProtocolCodec: JsonValueCodec[LoadBalancerServiceHTTPProtocol] = deriveJsonCodec
  given createImageRequestCodec: JsonValueCodec[CreateImageRequest] = deriveJsonCodec
  given getVolume200ResponseCodec: JsonValueCodec[GetVolume200Response] = deriveJsonCodec
  given deleteSubnetRequestCodec: JsonValueCodec[DeleteSubnetRequest] = deriveJsonCodec
  given changeImageProtectionRequestCodec: JsonValueCodec[ChangeImageProtectionRequest] = deriveJsonCodec
  given listImages200ResponseCodec: JsonValueCodec[ListImages200Response] = deriveJsonCodec
  given createFirewallResponseCodec: JsonValueCodec[CreateFirewallResponse] = deriveJsonCodec
  given firewallsResponseCodec: JsonValueCodec[FirewallsResponse] = deriveJsonCodec
  given createPrimaryIPResponseCodec: JsonValueCodec[CreatePrimaryIPResponse] = deriveJsonCodec
  given changeServerTypeRequestCodec: JsonValueCodec[ChangeServerTypeRequest] = deriveJsonCodec
  given changeZonePrimaryNameserversRequestCodec: JsonValueCodec[ChangeZonePrimaryNameserversRequest] = deriveJsonCodec
  given removeFromResourcesRequestCodec: JsonValueCodec[RemoveFromResourcesRequest] = deriveJsonCodec
  given listLoadBalancers200ResponseCodec: JsonValueCodec[ListLoadBalancers200Response] = deriveJsonCodec
  given changeTypeRequestCodec: JsonValueCodec[ChangeTypeRequest] = deriveJsonCodec
  given getFloatingIp200ResponseCodec: JsonValueCodec[GetFloatingIp200Response] = deriveJsonCodec
  given listFloatingIps200ResponseCodec: JsonValueCodec[ListFloatingIps200Response] = deriveJsonCodec
  given listDatacenters200ResponseCodec: JsonValueCodec[ListDatacenters200Response] = deriveJsonCodec
  given floatingIPActionsChangeProtectionRequestCodec: JsonValueCodec[FloatingIPActionsChangeProtectionRequest] =
    deriveJsonCodec
  given changeLoadBalancerProtectionRequestCodec: JsonValueCodec[ChangeLoadBalancerProtectionRequest] = deriveJsonCodec
  given createFirewallRequestCodec: JsonValueCodec[CreateFirewallRequest] = deriveJsonCodec
  given listNetworks200ResponseCodec: JsonValueCodec[ListNetworks200Response] = deriveJsonCodec
  given getImage200ResponseCodec: JsonValueCodec[GetImage200Response] = deriveJsonCodec
  given addLoadBalancerServiceRequestCodec: JsonValueCodec[AddLoadBalancerServiceRequest] = deriveJsonCodec
  given getServer200ResponseCodec: JsonValueCodec[GetServer200Response] = deriveJsonCodec
  given createZoneRequestRrsetsInnerCodec: JsonValueCodec[CreateZoneRequestRrsetsInner] = deriveJsonCodec
  given listFloatingIpActions200ResponseCodec: JsonValueCodec[ListFloatingIpActions200Response] = deriveJsonCodec
  given loadBalancerTargetTypeLabelSelectorCodec: JsonValueCodec[LoadBalancerTargetTypeLabelSelector] = deriveJsonCodec
  given listLoadBalancerTypes200ResponseCodec: JsonValueCodec[ListLoadBalancerTypes200Response] = deriveJsonCodec
  given createPlacementGroupRequestCodec: JsonValueCodec[CreatePlacementGroupRequest] = deriveJsonCodec
  given detachFromNetworkRequestCodec: JsonValueCodec[DetachFromNetworkRequest] = deriveJsonCodec
  given getLoadBalancerType200ResponseCodec: JsonValueCodec[GetLoadBalancerType200Response] = deriveJsonCodec
  given createLoadBalancerRequestTargetsInnerCodec: JsonValueCodec[CreateLoadBalancerRequestTargetsInner] =
    deriveJsonCodec
  given resetServerPassword201ResponseCodec: JsonValueCodec[ResetServerPassword201Response] = deriveJsonCodec
  given floatingIPActionsChangeDNSPtrRequestCodec: JsonValueCodec[FloatingIPActionsChangeDNSPtrRequest] =
    deriveJsonCodec
  given primaryIPActionsChangeProtectionRequestCodec: JsonValueCodec[PrimaryIPActionsChangeProtectionRequest] =
    deriveJsonCodec
  given createSshKeyRequestCodec: JsonValueCodec[CreateSshKeyRequest] = deriveJsonCodec
  given addZoneRrsetRecordsRequestCodec: JsonValueCodec[AddZoneRrsetRecordsRequest] = deriveJsonCodec
  given floatingIPUpdateRequestCodec: JsonValueCodec[FloatingIPUpdateRequest] = deriveJsonCodec
  given loadBalancerAlgorithmCodec: JsonValueCodec[LoadBalancerAlgorithm] = deriveJsonCodec
  given addSubnetRequestCodec: JsonValueCodec[AddSubnetRequest] = deriveJsonCodec
  given certificatesResponseCodec: JsonValueCodec[CertificatesResponse] = deriveJsonCodec
  given listIsos200ResponseCodec: JsonValueCodec[ListIsos200Response] = deriveJsonCodec
  given createNetwork201ResponseCodec: JsonValueCodec[CreateNetwork201Response] = deriveJsonCodec
  given requestServerConsole201ResponseCodec: JsonValueCodec[RequestServerConsole201Response] = deriveJsonCodec
  given deleteLoadBalancerServiceRequestCodec: JsonValueCodec[DeleteLoadBalancerServiceRequest] = deriveJsonCodec
  given attachVolumeRequestCodec: JsonValueCodec[AttachVolumeRequest] = deriveJsonCodec
  given actionListResponseCodec: JsonValueCodec[ActionListResponse] = deriveJsonCodec
  given listServers200ResponseCodec: JsonValueCodec[ListServers200Response] = deriveJsonCodec
  given listLocations200ResponseCodec: JsonValueCodec[ListLocations200Response] = deriveJsonCodec
  given placementGroupsResponseCodec: JsonValueCodec[PlacementGroupsResponse] = deriveJsonCodec
  given rebuildServerRequestCodec: JsonValueCodec[RebuildServerRequest] = deriveJsonCodec
  given createServerRequestCodec: JsonValueCodec[CreateServerRequest] = deriveJsonCodec
  given getPricing200ResponseCodec: JsonValueCodec[GetPricing200Response] = deriveJsonCodec
  given addRouteRequestCodec: JsonValueCodec[AddRouteRequest] = deriveJsonCodec
  given updateLoadBalancerServiceCodec: JsonValueCodec[UpdateLoadBalancerService] = deriveJsonCodec
  given primaryZoneCodec: JsonValueCodec[PrimaryZone] = deriveJsonCodec
  given firewallResponse1Codec: JsonValueCodec[FirewallResponse1] = deriveJsonCodec
  given createLoadBalancerRequestCodec: JsonValueCodec[CreateLoadBalancerRequest] = deriveJsonCodec
  given updateSshKeyRequestCodec: JsonValueCodec[UpdateSshKeyRequest] = deriveJsonCodec
  given setRulesRequestCodec: JsonValueCodec[SetRulesRequest] = deriveJsonCodec
  given changeZoneTtlRequestCodec: JsonValueCodec[ChangeZoneTtlRequest] = deriveJsonCodec
  given updateFirewallRequestCodec: JsonValueCodec[UpdateFirewallRequest] = deriveJsonCodec
  given deleteServer200ResponseCodec: JsonValueCodec[DeleteServer200Response] = deriveJsonCodec
  given certificateResponseCodec: JsonValueCodec[CertificateResponse] = deriveJsonCodec
  given updateCertificateRequestCodec: JsonValueCodec[UpdateCertificateRequest] = deriveJsonCodec
  given secondaryZoneCodec: JsonValueCodec[SecondaryZone] = deriveJsonCodec
  given deleteLoadBalancer201ResponseCodec: JsonValueCodec[DeleteLoadBalancer201Response] = deriveJsonCodec
  given createServerResponseCodec: JsonValueCodec[CreateServerResponse] = deriveJsonCodec
  given createCertificateResponseCodec: JsonValueCodec[CreateCertificateResponse] = deriveJsonCodec
  given applyToResourcesRequestCodec: JsonValueCodec[ApplyToResourcesRequest] = deriveJsonCodec
