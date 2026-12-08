/**
 * Hetzner Cloud API
 * # Overview  This is the official documentation for the Hetzner Cloud API.  ## Introduction  The Hetzner Cloud API operates over HTTPS and uses JSON as its data format. The API is a RESTful API and utilizes HTTP methods and HTTP status codes to specify requests and responses.  As an alternative to working directly with our API you may also consider to use:  - Our CLI program [hcloud](https://github.com/hetznercloud/cli) - Our [library for Go](https://github.com/hetznercloud/hcloud-go) - Our [library for Python](https://github.com/hetznercloud/hcloud-python)  You can find even more libraries, tools and integrations on our [Awesome List on GitHub](https://github.com/hetznercloud/awesome-hcloud).  ## Getting Started  To get started using the API you first need an API token. Sign in into the [Hetzner Console](https://console.hetzner.com/) choose a Project, go to `Security` → `API Tokens`, and generate a new token. Make sure to copy the token because it won’t be shown to you again. A token is bound to a Project, to interact with the API of another Project you have to create a new token inside the Project. Let’s say your new token is `LRK9DAWQ1ZAEFSrCNEEzLCUwhYX1U3g7wMg4dTlkkDC96fyDuyJ39nVbVjCKSDfj`.  You’re now ready to do your first request against the API. To get a list of all Servers in your Project, issue the example request on the right side using [curl](https://curl.se/).  Make sure to replace the token in the example command with the token you have just created. Since your Project probably does not contain any Servers yet, the example response will look like the response on the right side. We will almost always provide a resource root like `servers` inside the example response. A response can also contain a `meta` object with information like [Pagination](#description/pagination).  **Example Request**  ```shell curl -H \"Authorization: Bearer LRK9DAWQ1ZAEFSrCNEEzLCUwhYX1U3g7wMg4dTlkkDC96fyDuyJ39nVbVjCKSDfj\" \\   https://api.hetzner.cloud/v1/servers ```  **Example Response**  ```json {   \"servers\": [],   \"meta\": {     \"pagination\": {       \"page\": 1,       \"per_page\": 25,       \"previous_page\": null,       \"next_page\": null,       \"last_page\": 1,       \"total_entries\": 0     }   } } ```  ## Authentication  All requests to the Hetzner Cloud API must be authenticated via a API token. Include your secret API token in every request you send to the API with the `Authorization` HTTP header.  To create a new API token for your Project, switch into the [Hetzner Console](https://console.hetzner.com/) choose a Project, go to `Security` → `API Tokens`, and generate a new token.  **Example Authorization header**  ```http Authorization: Bearer LRK9DAWQ1ZAEFSrCNEEzLCUwhYX1U3g7wMg4dTlkkDC96fyDuyJ39nVbVjCKSDfj ```  ## Query Parameters  The API makes use of query parameters to sort and filter responses. The parameter names and values must be URI encoded according to [RFC2396](https://datatracker.ietf.org/doc/html/rfc2396). Query parameters of type `array` can be used multiple times:  **Example query parameters for pagination**  ``` https://api.hetzner.cloud/v1/certificates?page=1&page_size=12 ```  **Example use of multiple values for a parameter**  ``` https://api.hetzner.cloud/v1/certificates?type=uploaded&type=managed ```  **Example use of an encoded parameter**  ``` https://api.hetzner.cloud/v1/certificates?label_selector=key%3Dvalue ```  ## Errors  Errors are indicated by HTTP status codes. Further, the response of the request which generated the error contains an error code, an error message, and, optionally, error details. The schema of the error details object depends on the error code.  The error response contains the following keys:  | Keys      | Meaning                                                               | | --------- | --------------------------------------------------------------------- | | `code`    | Short string indicating the type of error (machine-parsable)          | | `message` | Textual description on what has gone wrong                            | | `details` | An object providing for details on the error (schema depends on code) |  **Example response**  ```json {   \"error\": {     \"code\": \"invalid_input\",     \"message\": \"invalid input in field 'broken_field': is too long\",     \"details\": {       \"fields\": [         {           \"name\": \"broken_field\",           \"messages\": [\"is too long\"]         }       ]     }   } } ```  ### Error Codes  | Status | Code | Description | | --- | --- | --- | | `400` | `json_error` | Invalid JSON input in your request. | | `401` | `unauthorized` | Request was made with an invalid or unknown token. | | `403` | `forbidden` | Insufficient permissions for this request. | | `403` | `maintenance` | Cannot perform operation due to maintenance. | | `403` | `resource_limit_exceeded` | Error when exceeding the maximum quantity of a resource for an account. | | `404` | `not_found` | Entity not found. | | `405` | `method_not_allowed` | The request method is not allowed | | `409` | `uniqueness_error` | One or more of the objects fields must be unique. | | `409` | `conflict` | The resource has changed during the request, please retry. | | `410` | `deprecated_api_endpoint` | The API endpoint functionality was removed. | | `412` | `resource_unavailable` | The requested resource is currently unavailable (e.g. not available for order). | | `422` | `invalid_input` | Error while parsing or processing the input. | | `422` | `service_error` | Error within a service. | | `422` | `unsupported_error` | The corresponding resource does not support the Action. | | `423` | `locked` | The item you are trying to access is locked (there is already an Action running). | | `423` | `protected` | The Action you are trying to start is protected for this resource. | | `429` | `rate_limit_exceeded` | Error when sending too many requests. | | `500` | `server_error` | Error within the API backend. | | `502` | `bad_gateway` | The request could not be answered by the API backend, please retry. | | `503` | `unavailable` | A service or product is currently not available. | | `504` | `timeout` | The request could not be answered in time, please retry. |  **invalid_input**  ```json {   \"error\": {     \"code\": \"invalid_input\",     \"message\": \"invalid input in field 'broken_field': is too long\",     \"details\": {       \"fields\": [         {           \"name\": \"broken_field\",           \"messages\": [\"is too long\"]         }       ]     }   } } ```  **uniqueness_error**  ```json {   \"error\": {     \"code\": \"uniqueness_error\",     \"message\": \"SSH key with the same fingerprint already exists\",     \"details\": {       \"fields\": [         {           \"name\": \"public_key\"         }       ]     }   } } ```  **resource_limit_exceeded**  ```json {   \"error\": {     \"code\": \"resource_limit_exceeded\",     \"message\": \"project limit exceeded\",     \"details\": {       \"limits\": [         {           \"name\": \"project_limit\"         }       ]     }   } } ```  **deprecated_api_endpoint**  ```json {   \"error\": {     \"code\": \"deprecated_api_endpoint\",     \"message\": \"API functionality was removed\",     \"details\": {       \"announcement\": \"https://docs.hetzner.cloud/changelog#2023-07-20-foo-endpoint-is-deprecated\"     }   } } ```  ## Actions  Actions represent asynchronous tasks within the API, targeting one or more resources. Triggering changes in the API may return a `running` action.  An action should be waited upon, until it reaches either the `success` or `error` state. Avoid polling the action's state too frequently to reduce the risk of exhausting your API requests and hitting the [rate limit](#description/rate-limiting).  If an action fails, it will contain details about the underlying error.  Once the asynchronous tasks have completed and the targeted resources are in a consistent state, the action is marked as succeeded.  In some cases, you may trigger multiple changes at once, and only wait for the returned actions at a later stage.  ## Labels  Labels are `key/value` pairs that can be attached to all resources.  Valid label keys have two segments: an optional prefix and name, separated by a slash (`/`). The name segment is required and must be a string of 63 characters or less, beginning and ending with an alphanumeric character (`[a-z0-9A-Z]`) with dashes (`-`), underscores (`_`), dots (`.`), and alphanumerics between. The prefix is optional. If specified, the prefix must be a DNS subdomain: a series of DNS labels separated by dots (`.`), not longer than 253 characters in total, followed by a slash (`/`).  Valid label values must be a string of 63 characters or less and must be empty or begin and end with an alphanumeric character (`[a-z0-9A-Z]`) with dashes (`-`), underscores (`_`), dots (`.`), and alphanumerics between.  The `hetzner.cloud/` prefix is reserved and cannot be used.  **Example Labels**  ```json {   \"labels\": {     \"environment\": \"development\",     \"service\": \"backend\",     \"example.com/my\": \"label\",     \"just-a-key\": \"\"   } } ```  ## Label Selector  For resources with labels, you can filter resources by their labels using the label selector query language.  | Expression           | Meaning                                              | | -------------------- | ---------------------------------------------------- | | `k==v` / `k=v`       | Value of key `k` does equal value `v`                | | `k!=v`               | Value of key `k` does not equal value `v`            | | `k`                  | Key `k` is present                                   | | `!k`                 | Key `k` is not present                               | | `k in (v1,v2,v3)`    | Value of key `k` is `v1`, `v2`, or `v3`              | | `k notin (v1,v2,v3)` | Value of key `k` is neither `v1`, nor `v2`, nor `v3` | | `k1==v,!k2`          | Value of key `k1` is `v` and key `k2` is not present |  ### Examples  - Returns all resources that have a `env=production` label and that don't have a `type=database` label:    `env=production,type!=database`  - Returns all resources that have a `env=testing` or `env=staging` label:    `env in (testing,staging)`  - Returns all resources that don't have a `type` label:    `!type`  ## Pagination  Responses which return multiple items support pagination. If they do support pagination, it can be controlled with following query string parameters:  - A `page` parameter specifies the page to fetch. The number of the first page is 1. For invalid values, page 1 is fetched. - A `per_page` parameter specifies the number of items returned per page. The default value is 25 and the maximum is 50, unless otherwise specified in the documentation. For invalid values, the default is used.  Responses contain a `Link` header with pagination information. This header is deprecated and will be removed in the future as [announced in the changelog](https://docs.hetzner.cloud/changelog#2026-10-12-link-header-deprecation).  Additionally, if the response body is JSON and the root object is an object, that object has a `pagination` object inside the `meta` object with pagination information:  **Example Pagination**  ```json {     \"servers\": [...],     \"meta\": {         \"pagination\": {             \"page\": 2,             \"per_page\": 25,             \"previous_page\": 1,             \"next_page\": 3,             \"last_page\": 4,             \"total_entries\": 100         }     } } ```  The keys `previous_page`, `next_page`, `last_page`, and `total_entries` may be `null` when on the first page, last page, or when the total number of entries is unknown.  **Example Pagination Link header**  ```http Link: <https://api.hetzner.cloud/v1/actions?page=2&per_page=5>; rel=\"prev\",       <https://api.hetzner.cloud/v1/actions?page=4&per_page=5>; rel=\"next\",       <https://api.hetzner.cloud/v1/actions?page=6&per_page=5>; rel=\"last\" ```  Line breaks have been added for display purposes only and responses may only contain some of the above `rel` values.  ## Rate Limiting  All requests, whether they are authenticated or not, are subject to rate limiting. If you have reached your limit, your requests will be handled with a `429 Too Many Requests` error. Burst requests are allowed. Responses contain several headers which provide information about your current rate limit status.  - The `RateLimit-Limit` header contains the total number of requests you can perform per hour. - The `RateLimit-Remaining` header contains the number of requests remaining in the current rate limit time frame. - The `RateLimit-Reset` header contains a UNIX timestamp of the point in time when your rate limit will have recovered, and you will have the full number of requests available again.  The default limit is 3600 requests per hour and per Project. The number of remaining requests increases gradually. For example, when your limit is 3600 requests per hour, the number of remaining requests will increase by 1 every second.  ## Server Metadata  Your Server can discover metadata about itself by doing a HTTP request to specific URLs. The following data is available:  | Data              | Format | Contents                                                     | | ----------------- | ------ | ------------------------------------------------------------ | | hostname          | text   | Name of the Server as set in the api                         | | instance-id       | number | ID of the server                                             | | public-ipv4       | text   | Primary public IPv4 address                                  | | private-networks  | yaml   | Details about the private networks the Server is attached to | | availability-zone | text   | Name of the availability zone that Server runs in            | | region            | text   | Network zone, e.g. eu-central                                |  **Example: Summary**  ```shell $ curl http://169.254.169.254/hetzner/v1/metadata ```  ```yaml availability-zone: hel1-dc2 hostname: my-server instance-id: 42 public-ipv4: 1.2.3.4 region: eu-central ```  **Example: Hostname**  ```shell $ curl http://169.254.169.254/hetzner/v1/metadata/hostname my-server ```  **Example: Instance ID**  ```shell $ curl http://169.254.169.254/hetzner/v1/metadata/instance-id 42 ```  **Example: Public IPv4**  ```shell $ curl http://169.254.169.254/hetzner/v1/metadata/public-ipv4 1.2.3.4 ```  **Example: Private Networks**  ```shell $ curl http://169.254.169.254/hetzner/v1/metadata/private-networks ```  ```yaml - ip: 10.0.0.2   alias_ips: [10.0.0.3, 10.0.0.4]   interface_num: 1   mac_address: 86:00:00:2a:7d:e0   network_id: 1234   network_name: nw-test1   network: 10.0.0.0/8   subnet: 10.0.0.0/24   gateway: 10.0.0.1 - ip: 192.168.0.2   alias_ips: []   interface_num: 2   mac_address: 86:00:00:2a:7d:e1   network_id: 4321   network_name: nw-test2   network: 192.168.0.0/16   subnet: 192.168.0.0/24   gateway: 192.168.0.1 ```  **Example: Availability Zone**  ```shell $ curl http://169.254.169.254/hetzner/v1/metadata/availability-zone hel1-dc2 ```  **Example: Region**  ```shell $ curl http://169.254.169.254/hetzner/v1/metadata/region eu-central ```  ## Sorting  Some responses which return multiple items support sorting. If they do support sorting the documentation states which fields can be used for sorting. You specify sorting with the `sort` query string parameter. You can sort by multiple fields. You can set the sort direction by appending `:asc` or `:desc` to the field name. By default, ascending sorting is used.  **Example: Sorting**  ``` https://api.hetzner.cloud/v1/actions?sort=status https://api.hetzner.cloud/v1/actions?sort=status:asc https://api.hetzner.cloud/v1/actions?sort=status:desc https://api.hetzner.cloud/v1/actions?sort=status:asc&sort=command:desc ```  Sorting parameters are applied in the order they are provided. Invalid sorting parameters (e.g. providing contrary sorting orders like `sort=status:asc&sort=status:desc`) are ignored.  ## Deprecation Notices  You can find all announced deprecations in our [Changelog](/changelog). 
 *
 * The version of the OpenAPI document: 1.0.0
 * 
 *
 * NOTE: This class is auto generated by OpenAPI Generator (https://openapi-generator.tech).
 * https://openapi-generator.tech
 * Do not edit the class manually.
 */
package hcloud.api

import hcloud.models.ActionListResponseWithMeta
import hcloud.models.ActionResponse
import hcloud.models.AddLoadBalancerServiceRequest
import hcloud.models.AttachLoadBalancerToNetworkRequest
import hcloud.models.ChangeLoadBalancerProtectionRequest
import hcloud.models.ChangeLoadbalancerDnsPtrRequest
import hcloud.models.ChangeTypeRequest
import hcloud.models.ClientErrorResponse
import hcloud.models.CreateLoadBalancerRequestTargetsInner
import hcloud.models.DeleteLoadBalancerServiceRequest
import hcloud.models.DetachLoadBalancerFromNetworkRequest
import hcloud.models.LoadBalancerAlgorithm
import hcloud.models.RemoveTargetRequest
import hcloud.models.ServerErrorResponse
import hcloud.models.UpdateLoadBalancerService
import hcloud.JsonSupport.{*, given}
import hcloud.FormStyleFormat
import hcloud.ParamEncoding
import hcloud.ApiKeyLocation
import hcloud.PathStyleFormat
import hcloud.Helpers.*
import sttp.client4.jsoniter.*
import sttp.client4.*
import sttp.model.Method

object LoadBalancerActions:
  def apply(baseUrl: String = "https://api.hetzner.cloud/v1"): LoadBalancerActions[hcloud.Authorization.NoAuthorization.type] = LoadBalancerActions(baseUrl, hcloud.Authorization.NoAuthorization)
  def withBasicAuth(baseUrl: String, username: String, password: String): LoadBalancerActions[hcloud.Authorization.BasicAuth] =
    LoadBalancerActions(baseUrl, hcloud.Authorization.BasicAuth(username, password))

  def withApiKeyAuth(baseUrl: String, apiKey: String): LoadBalancerActions[hcloud.Authorization.ApiKey] =
    LoadBalancerActions(baseUrl, hcloud.Authorization.ApiKey(apiKey))

  def withBearerTokenAuth(baseUrl: String, token: String): LoadBalancerActions[hcloud.Authorization.BearerToken] =
    LoadBalancerActions(baseUrl, hcloud.Authorization.BearerToken(token))

case class LoadBalancerActions[Auth <: hcloud.Authorization] private (baseUrl: String, authConfig: hcloud.Authorization):
  def withBasicAuth(username: String, password: String): LoadBalancerActions[hcloud.Authorization.BasicAuth] =
    copy(authConfig = hcloud.Authorization.BasicAuth(username, password))

  def withApiKeyAuth(apiKey: String): LoadBalancerActions[hcloud.Authorization.ApiKey] =
    copy(authConfig = hcloud.Authorization.ApiKey(apiKey))

  def withNoAuth: LoadBalancerActions[hcloud.Authorization.NoAuthorization.type] =
    copy(authConfig = hcloud.Authorization.NoAuthorization)

  def withBearerTokenAuth(token: String): LoadBalancerActions[hcloud.Authorization.BearerToken] =
    copy(authConfig = hcloud.Authorization.BearerToken(token))

  /**
   * Adds a service to a Load Balancer.  #### Operation specific errors  | Status | Code | Description | | --- | --- | --- | | `412` | `source_port_already_used` | The source port you are trying to add is already in use | 
   * 
   * Expected answers:
   *   code 201 : ActionResponse (Request succeeded.)
   *   code 4XX : ClientErrorResponse (Request failed with a user error.)
   *   code 5XX : ServerErrorResponse (Request failed with a server error.)
   * 
   * Available security schemes:
   *   APIToken (http)
   * 
   * @param id ID of the Load Balancer.
   * @param addLoadBalancerServiceRequest 
   */
  def addLoadBalancerService(id: Long, addLoadBalancerServiceRequest: AddLoadBalancerServiceRequest)(using Auth <:< hcloud.Authorization.BearerToken): sttp.client4.Request[Either[ResponseException[String], ActionResponse]] =
    val idPathParam = ParamEncoding.path("id", id, PathStyleFormat.SIMPLE, false)
    val requestURL =
      ParamEncoding.url(baseUrl, "load_balancers", idPathParam, "actions", "add_service")

    basicRequest
      .method(Method.POST, requestURL)
      .contentType("application/json")
      .auth(authConfig)
      .body(asJson(addLoadBalancerServiceRequest))
      .response(asJson[ActionResponse])

  /**
   * Adds a target to a Load Balancer.  #### Operation specific errors  | Status | Code | Description | | --- | --- | --- | | `422` | `ip_not_in_vswitch_subnet` | The IP you are trying to add does not belong to the vswitch subnet of the attached network | | `422` | `ip_not_owned` | The IP you are trying to add as a target is not owned by the Project owner | | `422` | `ip_not_assigned_to_server` | The specified IP is neither the Primary IPv4 address nor in the IPv6 subnet of the given Server | | `422` | `load_balancer_public_interface_disabled` | The Load Balancer's public network interface is disabled | | `422` | `load_balancer_not_attached_to_network` | The Load Balancer is not attached to a network | | `422` | `network_has_no_vswitch_subnet` | The given IP is private but attached network does not have a vswitch subnet | | `422` | `resolve_cloud_private_targets_error` | The server you are trying to add as a target is not attached to the same network as the Load Balancer | | `422` | `resolve_cloud_public_targets_error` | The server that you are trying to add as a public target does not have a public IPv4 address | | `422` | `target_already_defined` | The Load Balancer target you are trying to define is already defined | 
   * 
   * Expected answers:
   *   code 201 : ActionResponse (Request succeeded.)
   *   code 4XX : ClientErrorResponse (Request failed with a user error.)
   *   code 5XX : ServerErrorResponse (Request failed with a server error.)
   * 
   * Available security schemes:
   *   APIToken (http)
   * 
   * @param id ID of the Load Balancer.
   * @param createLoadBalancerRequestTargetsInner 
   */
  def addLoadBalancerTarget(id: Long, createLoadBalancerRequestTargetsInner: CreateLoadBalancerRequestTargetsInner)(using Auth <:< hcloud.Authorization.BearerToken): sttp.client4.Request[Either[ResponseException[String], ActionResponse]] =
    val idPathParam = ParamEncoding.path("id", id, PathStyleFormat.SIMPLE, false)
    val requestURL =
      ParamEncoding.url(baseUrl, "load_balancers", idPathParam, "actions", "add_target")

    basicRequest
      .method(Method.POST, requestURL)
      .contentType("application/json")
      .auth(authConfig)
      .body(asJson(createLoadBalancerRequestTargetsInner))
      .response(asJson[ActionResponse])

  /**
   * Attach a Load Balancer to a Network.  #### Operation specific errors  | Status | Code | Description | | --- | --- | --- | | `422` | `load_balancer_already_attached` | The Load Balancer is already attached to a network | | `422` | `ip_not_available` | The provided Network IP is not available | | `422` | `no_subnet_available` | No Subnet or IP is available for the Load Balancer within the network | 
   * 
   * Expected answers:
   *   code 201 : ActionResponse (Request succeeded.)
   *   code 4XX : ClientErrorResponse (Request failed with a user error.)
   *   code 5XX : ServerErrorResponse (Request failed with a server error.)
   * 
   * Available security schemes:
   *   APIToken (http)
   * 
   * @param id ID of the Load Balancer.
   * @param attachLoadBalancerToNetworkRequest 
   */
  def attachLoadBalancerToNetwork(id: Long, attachLoadBalancerToNetworkRequest: AttachLoadBalancerToNetworkRequest)(using Auth <:< hcloud.Authorization.BearerToken): sttp.client4.Request[Either[ResponseException[String], ActionResponse]] =
    val idPathParam = ParamEncoding.path("id", id, PathStyleFormat.SIMPLE, false)
    val requestURL =
      ParamEncoding.url(baseUrl, "load_balancers", idPathParam, "actions", "attach_to_network")

    basicRequest
      .method(Method.POST, requestURL)
      .contentType("application/json")
      .auth(authConfig)
      .body(asJson(attachLoadBalancerToNetworkRequest))
      .response(asJson[ActionResponse])

  /**
   * Change the algorithm that determines to which target new requests are sent. 
   * 
   * Expected answers:
   *   code 201 : ActionResponse (Request succeeded.)
   *   code 4XX : ClientErrorResponse (Request failed with a user error.)
   *   code 5XX : ServerErrorResponse (Request failed with a server error.)
   * 
   * Available security schemes:
   *   APIToken (http)
   * 
   * @param id ID of the Load Balancer.
   * @param loadBalancerAlgorithm 
   */
  def changeLoadBalancerAlgorithm(id: Long, loadBalancerAlgorithm: LoadBalancerAlgorithm)(using Auth <:< hcloud.Authorization.BearerToken): sttp.client4.Request[Either[ResponseException[String], ActionResponse]] =
    val idPathParam = ParamEncoding.path("id", id, PathStyleFormat.SIMPLE, false)
    val requestURL =
      ParamEncoding.url(baseUrl, "load_balancers", idPathParam, "actions", "change_algorithm")

    basicRequest
      .method(Method.POST, requestURL)
      .contentType("application/json")
      .auth(authConfig)
      .body(asJson(loadBalancerAlgorithm))
      .response(asJson[ActionResponse])

  /**
   * Changes the hostname that will appear when getting the hostname belonging to the public IPs (IPv4 and IPv6) of this Load Balancer.  Floating IPs assigned to the Server are not affected by this. 
   * 
   * Expected answers:
   *   code 201 : ActionResponse (Request succeeded.)
   *   code 4XX : ClientErrorResponse (Request failed with a user error.)
   *   code 5XX : ServerErrorResponse (Request failed with a server error.)
   * 
   * Available security schemes:
   *   APIToken (http)
   * 
   * @param id ID of the Load Balancer.
   * @param changeLoadbalancerDnsPtrRequest Select the IP address for which to change the DNS entry by passing `ip`. It can be either IPv4 or IPv6. The target hostname is set by passing `dns_ptr`, which must be a fully qualified domain name (FQDN) without trailing dot.
   */
  def changeLoadBalancerDnsPtr(id: Long, changeLoadbalancerDnsPtrRequest: ChangeLoadbalancerDnsPtrRequest)(using Auth <:< hcloud.Authorization.BearerToken): sttp.client4.Request[Either[ResponseException[String], ActionResponse]] =
    val idPathParam = ParamEncoding.path("id", id, PathStyleFormat.SIMPLE, false)
    val requestURL =
      ParamEncoding.url(baseUrl, "load_balancers", idPathParam, "actions", "change_dns_ptr")

    basicRequest
      .method(Method.POST, requestURL)
      .contentType("application/json")
      .auth(authConfig)
      .body(asJson(changeLoadbalancerDnsPtrRequest))
      .response(asJson[ActionResponse])

  /**
   * Changes the protection configuration of a Load Balancer. 
   * 
   * Expected answers:
   *   code 201 : ActionResponse (Request succeeded.)
   *   code 4XX : ClientErrorResponse (Request failed with a user error.)
   *   code 5XX : ServerErrorResponse (Request failed with a server error.)
   * 
   * Available security schemes:
   *   APIToken (http)
   * 
   * @param id ID of the Load Balancer.
   * @param changeLoadBalancerProtectionRequest 
   */
  def changeLoadBalancerProtection(id: Long, changeLoadBalancerProtectionRequest: ChangeLoadBalancerProtectionRequest)(using Auth <:< hcloud.Authorization.BearerToken): sttp.client4.Request[Either[ResponseException[String], ActionResponse]] =
    val idPathParam = ParamEncoding.path("id", id, PathStyleFormat.SIMPLE, false)
    val requestURL =
      ParamEncoding.url(baseUrl, "load_balancers", idPathParam, "actions", "change_protection")

    basicRequest
      .method(Method.POST, requestURL)
      .contentType("application/json")
      .auth(authConfig)
      .body(asJson(changeLoadBalancerProtectionRequest))
      .response(asJson[ActionResponse])

  /**
   * Changes the type (Max Services, Max Targets and Max Connections) of a Load Balancer.  #### Operation specific errors  | Status | Code | Description | | --- | --- | --- | | `422` | `invalid_load_balancer_type` | The Load Balancer type does not fit for the given Load Balancer | 
   * 
   * Expected answers:
   *   code 201 : ActionResponse (Request succeeded.)
   *   code 4XX : ClientErrorResponse (Request failed with a user error.)
   *   code 5XX : ServerErrorResponse (Request failed with a server error.)
   * 
   * Available security schemes:
   *   APIToken (http)
   * 
   * @param id ID of the Load Balancer.
   * @param changeTypeRequest 
   */
  def changeLoadBalancerType(id: Long, changeTypeRequest: ChangeTypeRequest)(using Auth <:< hcloud.Authorization.BearerToken): sttp.client4.Request[Either[ResponseException[String], ActionResponse]] =
    val idPathParam = ParamEncoding.path("id", id, PathStyleFormat.SIMPLE, false)
    val requestURL =
      ParamEncoding.url(baseUrl, "load_balancers", idPathParam, "actions", "change_type")

    basicRequest
      .method(Method.POST, requestURL)
      .contentType("application/json")
      .auth(authConfig)
      .body(asJson(changeTypeRequest))
      .response(asJson[ActionResponse])

  /**
   * Delete a service of a Load Balancer. 
   * 
   * Expected answers:
   *   code 201 : ActionResponse (Request succeeded.)
   *   code 4XX : ClientErrorResponse (Request failed with a user error.)
   *   code 5XX : ServerErrorResponse (Request failed with a server error.)
   * 
   * Available security schemes:
   *   APIToken (http)
   * 
   * @param id ID of the Load Balancer.
   * @param deleteLoadBalancerServiceRequest 
   */
  def deleteLoadBalancerService(id: Long, deleteLoadBalancerServiceRequest: DeleteLoadBalancerServiceRequest)(using Auth <:< hcloud.Authorization.BearerToken): sttp.client4.Request[Either[ResponseException[String], ActionResponse]] =
    val idPathParam = ParamEncoding.path("id", id, PathStyleFormat.SIMPLE, false)
    val requestURL =
      ParamEncoding.url(baseUrl, "load_balancers", idPathParam, "actions", "delete_service")

    basicRequest
      .method(Method.POST, requestURL)
      .contentType("application/json")
      .auth(authConfig)
      .body(asJson(deleteLoadBalancerServiceRequest))
      .response(asJson[ActionResponse])

  /**
   * Detaches a Load Balancer from a network. 
   * 
   * Expected answers:
   *   code 201 : ActionResponse (Request succeeded.)
   *   code 4XX : ClientErrorResponse (Request failed with a user error.)
   *   code 5XX : ServerErrorResponse (Request failed with a server error.)
   * 
   * Available security schemes:
   *   APIToken (http)
   * 
   * @param id ID of the Load Balancer.
   * @param detachLoadBalancerFromNetworkRequest 
   */
  def detachLoadBalancerFromNetwork(id: Long, detachLoadBalancerFromNetworkRequest: DetachLoadBalancerFromNetworkRequest)(using Auth <:< hcloud.Authorization.BearerToken): sttp.client4.Request[Either[ResponseException[String], ActionResponse]] =
    val idPathParam = ParamEncoding.path("id", id, PathStyleFormat.SIMPLE, false)
    val requestURL =
      ParamEncoding.url(baseUrl, "load_balancers", idPathParam, "actions", "detach_from_network")

    basicRequest
      .method(Method.POST, requestURL)
      .contentType("application/json")
      .auth(authConfig)
      .body(asJson(detachLoadBalancerFromNetworkRequest))
      .response(asJson[ActionResponse])

  /**
   * Disable the public interface of a Load Balancer. The Load Balancer will be not accessible from the internet via its public IPs.  #### Operation specific errors  | Status | Code | Description | | --- | --- | --- | | `422` | `load_balancer_not_attached_to_network` | The Load Balancer is not attached to a network | | `422` | `targets_without_use_private_ip` | The Load Balancer has targets that use the public IP instead of the private IP | 
   * 
   * Expected answers:
   *   code 201 : ActionResponse (Request succeeded.)
   *   code 4XX : ClientErrorResponse (Request failed with a user error.)
   *   code 5XX : ServerErrorResponse (Request failed with a server error.)
   * 
   * Available security schemes:
   *   APIToken (http)
   * 
   * @param id ID of the Load Balancer.
   */
  def disableLoadBalancerPublicInterface(id: Long)(using Auth <:< hcloud.Authorization.BearerToken): sttp.client4.Request[Either[ResponseException[String], ActionResponse]] =
    val idPathParam = ParamEncoding.path("id", id, PathStyleFormat.SIMPLE, false)
    val requestURL =
      ParamEncoding.url(baseUrl, "load_balancers", idPathParam, "actions", "disable_public_interface")

    basicRequest
      .method(Method.POST, requestURL)
      .auth(authConfig)
      .response(asJson[ActionResponse])

  /**
   * Enable the public interface of a Load Balancer. The Load Balancer will be accessible from the internet via its public IPs. 
   * 
   * Expected answers:
   *   code 201 : ActionResponse (Request succeeded.)
   *   code 4XX : ClientErrorResponse (Request failed with a user error.)
   *   code 5XX : ServerErrorResponse (Request failed with a server error.)
   * 
   * Available security schemes:
   *   APIToken (http)
   * 
   * @param id ID of the Load Balancer.
   */
  def enableLoadBalancerPublicInterface(id: Long)(using Auth <:< hcloud.Authorization.BearerToken): sttp.client4.Request[Either[ResponseException[String], ActionResponse]] =
    val idPathParam = ParamEncoding.path("id", id, PathStyleFormat.SIMPLE, false)
    val requestURL =
      ParamEncoding.url(baseUrl, "load_balancers", idPathParam, "actions", "enable_public_interface")

    basicRequest
      .method(Method.POST, requestURL)
      .auth(authConfig)
      .response(asJson[ActionResponse])

  /**
   * **Deprecated**: This operation is deprecated, see our [changelog](https://docs.hetzner.cloud/changelog#2026-04-30-deprecate-get-resource-action-endpoints) for more details.  Returns a specific Action for a Load Balancer. 
   * 
   * Expected answers:
   *   code 200 : ActionResponse (Request succeeded.)
   *   code 4XX : ClientErrorResponse (Request failed with a user error.)
   *   code 5XX : ServerErrorResponse (Request failed with a server error.)
   * 
   * Available security schemes:
   *   APIToken (http)
   * 
   * @param id ID of the Load Balancer.
   * @param actionId ID of the Action.
   */
  def getLoadBalancerAction(id: Long, actionId: Long)(using Auth <:< hcloud.Authorization.BearerToken): sttp.client4.Request[Either[ResponseException[String], ActionResponse]] =
    val idPathParam = ParamEncoding.path("id", id, PathStyleFormat.SIMPLE, false)
    val actionIdPathParam = ParamEncoding.path("action_id", actionId, PathStyleFormat.SIMPLE, false)
    val requestURL =
      ParamEncoding.url(baseUrl, "load_balancers", idPathParam, "actions", actionIdPathParam)

    basicRequest
      .method(Method.GET, requestURL)
      .auth(authConfig)
      .response(asJson[ActionResponse])

  /**
   * Returns a specific Action object. 
   * 
   * Expected answers:
   *   code 200 : ActionResponse (Request succeeded.)
   *   code 4XX : ClientErrorResponse (Request failed with a user error.)
   *   code 5XX : ServerErrorResponse (Request failed with a server error.)
   * 
   * Available security schemes:
   *   APIToken (http)
   * 
   * @param id ID of the Action.
   */
  def getLoadBalancersAction(id: Long)(using Auth <:< hcloud.Authorization.BearerToken): sttp.client4.Request[Either[ResponseException[String], ActionResponse]] =
    val idPathParam = ParamEncoding.path("id", id, PathStyleFormat.SIMPLE, false)
    val requestURL =
      ParamEncoding.url(baseUrl, "load_balancers", "actions", idPathParam)

    basicRequest
      .method(Method.GET, requestURL)
      .auth(authConfig)
      .response(asJson[ActionResponse])

  /**
   * Returns all Action objects for a Load Balancer. You can sort the results by using the `sort` URI parameter, and filter them with the `status` parameter. 
   * 
   * Expected answers:
   *   code 200 : ActionListResponseWithMeta (Request succeeded.)
   *   code 4XX : ClientErrorResponse (Request failed with a user error.)
   *   code 5XX : ServerErrorResponse (Request failed with a server error.)
   * 
   * Available security schemes:
   *   APIToken (http)
   * 
   * @param id ID of the Load Balancer.
   * @param sort Sort actions by field and direction. May be used multiple times.  For more information, see \"[Sorting](#description/sorting)\". 
   * @param status Filter the actions by status. May be used multiple times.  The response will only contain actions matching the specified statuses. 
   * @param page Page number to return. For more information, see \"[Pagination](#description/pagination)\".
   * @param perPage Maximum number of entries returned per page. For more information, see \"[Pagination](#description/pagination)\".
   */
  def listLoadBalancerActions(id: Long, sort: Seq[ListLoadBalancerActionsEnums.Sort] = Seq.empty, status: Seq[ListLoadBalancerActionsEnums.Status] = Seq.empty, page: Option[Long] = scala.None, perPage: Option[Long] = scala.None)(using Auth <:< hcloud.Authorization.BearerToken): sttp.client4.Request[Either[ResponseException[String], ActionListResponseWithMeta]] =
    val idPathParam = ParamEncoding.path("id", id, PathStyleFormat.SIMPLE, false)
    val requestURL =
      ParamEncoding.url(baseUrl, "load_balancers", idPathParam, "actions")
        .addQuerySegments(ParamEncoding.query("sort", sort, FormStyleFormat.FORM, true))
        .addQuerySegments(ParamEncoding.query("status", status, FormStyleFormat.FORM, true))
        .addQuerySegments(ParamEncoding.query("page", page, FormStyleFormat.FORM, true))
        .addQuerySegments(ParamEncoding.query("per_page", perPage, FormStyleFormat.FORM, true))

    basicRequest
      .method(Method.GET, requestURL)
      .auth(authConfig)
      .response(asJson[ActionListResponseWithMeta])

  /**
   * Returns all Action objects. You can `sort` the results by using the sort URI parameter, and filter them with the `status` and `id` parameter. 
   * 
   * Expected answers:
   *   code 200 : ActionListResponseWithMeta (Request succeeded.)
   *   code 4XX : ClientErrorResponse (Request failed with a user error.)
   *   code 5XX : ServerErrorResponse (Request failed with a server error.)
   * 
   * Available security schemes:
   *   APIToken (http)
   * 
   * @param id Filter the actions by ID. May be used multiple times.  The response will only contain actions matching the specified IDs. 
   * @param sort Sort actions by field and direction. May be used multiple times.  For more information, see \"[Sorting](#description/sorting)\". 
   * @param status Filter the actions by status. May be used multiple times.  The response will only contain actions matching the specified statuses. 
   * @param page Page number to return. For more information, see \"[Pagination](#description/pagination)\".
   * @param perPage Maximum number of entries returned per page. For more information, see \"[Pagination](#description/pagination)\".
   */
  def listLoadBalancersActions(id: Seq[Long] = Seq.empty, sort: Seq[ListLoadBalancersActionsEnums.Sort] = Seq.empty, status: Seq[ListLoadBalancersActionsEnums.Status] = Seq.empty, page: Option[Long] = scala.None, perPage: Option[Long] = scala.None)(using Auth <:< hcloud.Authorization.BearerToken): sttp.client4.Request[Either[ResponseException[String], ActionListResponseWithMeta]] =
    val requestURL =
      ParamEncoding.url(baseUrl, "load_balancers", "actions")
        .addQuerySegments(ParamEncoding.query("id", id, FormStyleFormat.FORM, true))
        .addQuerySegments(ParamEncoding.query("sort", sort, FormStyleFormat.FORM, true))
        .addQuerySegments(ParamEncoding.query("status", status, FormStyleFormat.FORM, true))
        .addQuerySegments(ParamEncoding.query("page", page, FormStyleFormat.FORM, true))
        .addQuerySegments(ParamEncoding.query("per_page", perPage, FormStyleFormat.FORM, true))

    basicRequest
      .method(Method.GET, requestURL)
      .auth(authConfig)
      .response(asJson[ActionListResponseWithMeta])

  /**
   * Removes a target from a Load Balancer. 
   * 
   * Expected answers:
   *   code 201 : ActionResponse (Request succeeded.)
   *   code 4XX : ClientErrorResponse (Request failed with a user error.)
   *   code 5XX : ServerErrorResponse (Request failed with a server error.)
   * 
   * Available security schemes:
   *   APIToken (http)
   * 
   * @param id ID of the Load Balancer.
   * @param removeTargetRequest 
   */
  def removeLoadBalancerTarget(id: Long, removeTargetRequest: RemoveTargetRequest)(using Auth <:< hcloud.Authorization.BearerToken): sttp.client4.Request[Either[ResponseException[String], ActionResponse]] =
    val idPathParam = ParamEncoding.path("id", id, PathStyleFormat.SIMPLE, false)
    val requestURL =
      ParamEncoding.url(baseUrl, "load_balancers", idPathParam, "actions", "remove_target")

    basicRequest
      .method(Method.POST, requestURL)
      .contentType("application/json")
      .auth(authConfig)
      .body(asJson(removeTargetRequest))
      .response(asJson[ActionResponse])

  /**
   * Updates a Load Balancer Service.  #### Operation specific errors  | Status | Code | Description | | --- | --- | --- | | `422` | `source_port_already_used` | The source port you are trying to add is already in use | 
   * 
   * Expected answers:
   *   code 201 : ActionResponse (Request succeeded.)
   *   code 4XX : ClientErrorResponse (Request failed with a user error.)
   *   code 5XX : ServerErrorResponse (Request failed with a server error.)
   * 
   * Available security schemes:
   *   APIToken (http)
   * 
   * @param id ID of the Load Balancer.
   * @param updateLoadBalancerService 
   */
  def updateLoadBalancerService(id: Long, updateLoadBalancerService: UpdateLoadBalancerService)(using Auth <:< hcloud.Authorization.BearerToken): sttp.client4.Request[Either[ResponseException[String], ActionResponse]] =
    val idPathParam = ParamEncoding.path("id", id, PathStyleFormat.SIMPLE, false)
    val requestURL =
      ParamEncoding.url(baseUrl, "load_balancers", idPathParam, "actions", "update_service")

    basicRequest
      .method(Method.POST, requestURL)
      .contentType("application/json")
      .auth(authConfig)
      .body(asJson(updateLoadBalancerService))
      .response(asJson[ActionResponse])

end LoadBalancerActions

/** Inline enum parameters of listLoadBalancerActions. */
object ListLoadBalancerActionsEnums:
  enum Sort:
    case `id`
    case `id:asc`
    case `id:desc`
    case `command`
    case `command:asc`
    case `command:desc`
    case `status`
    case `status:asc`
    case `status:desc`
    case `started`
    case `started:asc`
    case `started:desc`
    case `finished`
    case `finished:asc`
    case `finished:desc`

  object Sort:
    import com.github.plokhotnyuk.jsoniter_scala.macros.*
    import com.github.plokhotnyuk.jsoniter_scala.core.*
    /** Reads and writes the wire value, given in the order of the cases. */
    given sortCodec: JsonValueCodec[Sort] = hcloud.EnumCodec(
      Sort.values,
      "id",
      "id:asc",
      "id:desc",
      "command",
      "command:asc",
      "command:desc",
      "status",
      "status:asc",
      "status:desc",
      "started",
      "started:asc",
      "started:desc",
      "finished",
      "finished:asc",
      "finished:desc",
    )
  enum Status:
    case `running`
    case `success`
    case `error`

  object Status:
    import com.github.plokhotnyuk.jsoniter_scala.macros.*
    import com.github.plokhotnyuk.jsoniter_scala.core.*
    /** Reads and writes the wire value, given in the order of the cases. */
    given statusCodec: JsonValueCodec[Status] = hcloud.EnumCodec(
      Status.values,
      "running",
      "success",
      "error",
    )

/** Inline enum parameters of listLoadBalancersActions. */
object ListLoadBalancersActionsEnums:
  enum Sort:
    case `id`
    case `id:asc`
    case `id:desc`
    case `command`
    case `command:asc`
    case `command:desc`
    case `status`
    case `status:asc`
    case `status:desc`
    case `started`
    case `started:asc`
    case `started:desc`
    case `finished`
    case `finished:asc`
    case `finished:desc`

  object Sort:
    import com.github.plokhotnyuk.jsoniter_scala.macros.*
    import com.github.plokhotnyuk.jsoniter_scala.core.*
    /** Reads and writes the wire value, given in the order of the cases. */
    given sortCodec: JsonValueCodec[Sort] = hcloud.EnumCodec(
      Sort.values,
      "id",
      "id:asc",
      "id:desc",
      "command",
      "command:asc",
      "command:desc",
      "status",
      "status:asc",
      "status:desc",
      "started",
      "started:asc",
      "started:desc",
      "finished",
      "finished:asc",
      "finished:desc",
    )
  enum Status:
    case `running`
    case `success`
    case `error`

  object Status:
    import com.github.plokhotnyuk.jsoniter_scala.macros.*
    import com.github.plokhotnyuk.jsoniter_scala.core.*
    /** Reads and writes the wire value, given in the order of the cases. */
    given statusCodec: JsonValueCodec[Status] = hcloud.EnumCodec(
      Status.values,
      "running",
      "success",
      "error",
    )
