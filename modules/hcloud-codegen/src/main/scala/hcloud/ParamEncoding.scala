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
package hcloud

import scala.quoted.*
import sttp.model.Uri.QuerySegment
import com.github.plokhotnyuk.jsoniter_scala.core.JsonValueCodec

/** Serializes operation parameters. The encoding is derived at compile time from the
  * parameter's type and checked against its location and style; every problem is
  * reported at once, with the path to the field that has it. Styles and `explode`
  * must be literals, as the generated code passes them.
  */
object ParamEncoding:
  inline def query[T](
      inline name: String, value: T, inline format: FormStyleFormat, inline explode: Boolean,
      inline allowReserved: Boolean = false): Seq[QuerySegment] =
    ${ ParamDerivation.queryImpl[T]('name, 'value, 'format, 'explode, 'allowReserved) }

  /** Parameters with `content: application/json`: the value as JSON, in any location; an
    * optional one left at `None` is not sent.
    */
  inline def queryJson[T](inline name: String, value: T): Seq[QuerySegment] =
    ${ ParamDerivation.queryJsonImpl[T]('name, 'value) }

  inline def headerJson[T](inline name: String, value: T): Map[String, String] =
    ${ ParamDerivation.headerJsonImpl[T]('name, 'value) }

  inline def pathJson[T](value: T): String =
    ${ ParamDerivation.pathJsonImpl[T]('value) }

  inline def cookieJson[T](inline name: String, value: T): Seq[(String, String)] =
    ${ ParamDerivation.cookieJsonImpl[T]('name, 'value) }

  /** A field of an application/x-www-form-urlencoded or multipart body. */
  inline def form[T](inline name: String, value: T, inline format: FormStyleFormat, inline explode: Boolean): Seq[(String, String)] =
    ${ ParamDerivation.formImpl[T]('name, 'value, 'format, 'explode) }

  /** A value as JSON, e.g. an object part of a multipart body. */
  inline def json[T](value: T): String =
    ${ ParamDerivation.jsonImpl[T]('value) }

  inline def header[T](inline name: String, value: T, inline explode: Boolean): Map[String, String] =
    ${ ParamDerivation.headerImpl[T]('name, 'value, 'explode) }

  inline def path[T](inline name: String, value: T, inline style: PathStyleFormat, inline explode: Boolean): String =
    ${ ParamDerivation.pathImpl[T]('name, 'value, 'style, 'explode) }

  /** The request URL: the base URL, then path segments that are already percent-encoded (the
    * generator encodes the spec's literal text, `path` the parameter values).
    */
  def url(baseUrl: String, segments: String*): sttp.model.Uri =
    sttp.model.Uri.unsafeParse(baseUrl).addPathSegments(segments.map(sttp.model.Uri.Segment(_, identity)))

  inline def cookie[T](inline name: String, value: T, inline explode: Boolean): Seq[(String, String)] =
    ${ ParamDerivation.cookieImpl[T]('name, 'value, 'explode) }

object ParamDerivation:

  /** One problem, with the path to the field that has it. Collected, reported once. */
  final case class DerivationError(path: List[String], tpe: String, message: String, hint: Option[String])

  /** What derivation found, statically. `Custom` is a type sent by the user's ParamEncoder,
    * whose output is only known at run time. `Invalid` stands in for a part that failed, so
    * the style check can still run over the rest and report everything in one go.
    */
  enum Shape(name: TypeName):
    case Scalar(t: TypeName)                                extends Shape(t)
    case Items(t: TypeName)                                 extends Shape(t)
    case ObjectItems(t: TypeName, item: Shape)              extends Shape(t)
    case Custom(t: TypeName)                                extends Shape(t)
    case MapOf(t: TypeName, value: Shape)                   extends Shape(t)
    case Fields(t: TypeName, fields: List[(String, Shape)]) extends Shape(t)
    case Invalid                                            extends Shape(TypeName("?"))
    def tpe: String = name.value

  /** A type's printed name, only needed for an error message: printed on first use. */
  final class TypeName(show: => String):
    lazy val value: String = show

  /** Builds the code that encodes a value. It is called inside the splice that has the value,
    * e.g. the `v` of a generated `case Some(v)`, and must build its quotes with that splice's
    * `Quotes`, not with the one the encoder was derived under: an expression may only be used
    * within the scope it was created in (`-Xcheck-macros` reports a ScopeException otherwise).
    */
  type Encode[R] = Quotes ?=> Expr[Any] => Expr[R]

  final class DerivedEncoder(
      val shape: Shape,
      val encode: Encode[ParamValue],
      val encodeSingle: Option[Encode[String]]
  )

  /** `obj.field` for a case class field, built with the `Quotes` of the splice that `obj`
    * belongs to. The field is looked up among the case fields, as Select.unique fails on a name
    * that is overloaded too (a field called `equals`).
    */
  private def selectField(obj: Expr[Any], field: String)(using scope: Quotes): Expr[Any] =
    import scope.reflect.*
    val term = obj.asTerm
    Select(term, term.tpe.widen.dealias.typeSymbol.caseFields.find(_.name == field).get).asExpr

  /** Shared by every location: derive, check, report, then hand the value to `serialize`. */
  private def expand[T: Type, R: Type](name: Expr[String], value: Expr[T], location: String, detail: String,
      check: (Shape, List[String]) => List[DerivationError])(serialize: Expr[ParamValue] => Expr[R])(using Quotes): Expr[R] =
    import quotes.reflect.*
    val paramName = name.value.getOrElse("<parameter>")
    val derivation = EncoderDerivation()
    val encoder    = derivation.deriveEncoder[T](paramName)
    val errs       = derivation.errors ++ check(encoder.shape, List(paramName))
    if errs.nonEmpty then report.errorAndAbort(describe(s"$location `$paramName` ($detail)", derivation.showType[T], errs))
    serialize(encoder.encode(value))

  def queryImpl[T: Type](name: Expr[String], value: Expr[T], format: Expr[FormStyleFormat], explode: Expr[Boolean],
      allowReserved: Expr[Boolean])(using Quotes): Expr[Seq[QuerySegment]] =
    val style    = enumConstantName(format)
    val exploded = explode.valueOrAbort
    expand[T, Seq[QuerySegment]](name, value, "query parameter", s"style=${specStyleName(style)}, explode=$exploded",
      checkFormStyle(_, style, exploded, _))(v => '{ ParamSerializer.query($name, $v, $format, $explode, $allowReserved) })

  def formImpl[T: Type](name: Expr[String], value: Expr[T], format: Expr[FormStyleFormat], explode: Expr[Boolean])(
      using Quotes): Expr[Seq[(String, String)]] =
    val style    = enumConstantName(format)
    val exploded = explode.valueOrAbort
    expand[T, Seq[(String, String)]](name, value, "form field", s"style=${specStyleName(style)}, explode=$exploded",
      checkFormStyle(_, style, exploded, _))(v => '{ ParamSerializer.form($name, $v, $format, $explode) })

  /** The codec for `T`: one in scope (a model's companion, JsonSupport) or else derived here. */
  private def codecFor[T: Type](using Quotes): Expr[JsonValueCodec[T]] =
    Expr.summon[JsonValueCodec[T]].getOrElse('{ import JsonSupport.given; JsonSupport.deriveJsonCodec[T] })

  def jsonImpl[T: Type](value: Expr[T])(using Quotes): Expr[String] =
    '{ ParamSerializer.json($value)(using ${ codecFor[T] }) }

  /** The value of a `content: application/json` parameter as JSON, `None` for an unset option. */
  private def jsonContent[T: Type](value: Expr[T], asciiOnly: Boolean)(using Quotes): Expr[Option[String]] =
    def write[A: Type](v: Expr[A])(using Quotes): Expr[String] =
      if asciiOnly then '{ ParamSerializer.asciiJson($v)(using ${ codecFor[A] }) }
      else '{ ParamSerializer.json($v)(using ${ codecFor[A] }) }
    Type.of[T] match
      case '[Option[e]] => '{ ${ value.asExprOf[Option[e]] }.map(v => ${ write[e]('v) }) }
      case _            => '{ Some(${ write[T](value) }) }

  def queryJsonImpl[T: Type](name: Expr[String], value: Expr[T])(using Quotes): Expr[Seq[QuerySegment]] =
    '{ ParamSerializer.queryJson($name, ${ jsonContent(value, asciiOnly = false) }) }

  def headerJsonImpl[T: Type](name: Expr[String], value: Expr[T])(using Quotes): Expr[Map[String, String]] =
    '{ ParamSerializer.headerJson($name, ${ jsonContent(value, asciiOnly = true) }) }

  def pathJsonImpl[T: Type](value: Expr[T])(using Quotes): Expr[String] =
    '{ ParamSerializer.pathJson(${ jsonContent(value, asciiOnly = false) }) }

  def cookieJsonImpl[T: Type](name: Expr[String], value: Expr[T])(using Quotes): Expr[Seq[(String, String)]] =
    '{ ParamSerializer.cookieJson($name, ${ jsonContent(value, asciiOnly = false) }) }

  def headerImpl[T: Type](name: Expr[String], value: Expr[T], explode: Expr[Boolean])(using Quotes): Expr[Map[String, String]] =
    expand[T, Map[String, String]](name, value, "header", s"style=simple, explode=${explode.valueOrAbort}",
      checkFlat(_, "simple", _))(v => '{ ParamSerializer.header($name, $v, $explode) })

  def pathImpl[T: Type](name: Expr[String], value: Expr[T], style: Expr[PathStyleFormat], explode: Expr[Boolean])(using Quotes): Expr[String] =
    val s = enumConstantName(style)
    expand[T, String](name, value, "path parameter", s"style=${specStyleName(s)}, explode=${explode.valueOrAbort}",
      checkFlat(_, specStyleName(s), _))(v => '{ ParamSerializer.path($name, $v, $style, $explode) })

  def cookieImpl[T: Type](name: Expr[String], value: Expr[T], explode: Expr[Boolean])(using Quotes): Expr[Seq[(String, String)]] =
    val exploded = explode.valueOrAbort
    expand[T, Seq[(String, String)]](name, value, "cookie", s"style=form, explode=$exploded",
      checkFlat(_, "form", _))(v => '{ ParamSerializer.cookie($name, $v, $explode) })

  private def enumConstantName(e: Expr[Any])(using Quotes): String =
    import quotes.reflect.*
    def loop(t: Term): String = t match
      case Inlined(_, _, e) => loop(e)
      case Typed(e, _)      => loop(e)
      case other            => other.symbol.name
    loop(e.asTerm)

  /** The style as the OpenAPI spec spells it. */
  private def specStyleName(constant: String): String = constant match
    case "SPACEDELIMITED" => "spaceDelimited"
    case "PIPEDELIMITED"  => "pipeDelimited"
    case "DEEPOBJECT"     => "deepObject"
    case other            => other.toLowerCase

  private def describe(what: String, tpe: String, errs: List[DerivationError]): String =
    val lines = errs.map { e =>
      s"  - ${e.path.mkString(".")}: ${e.tpe}\n      ${e.message}" + e.hint.fold("")(h => s"\n      hint: $h")
    }
    s"Cannot serialize $what of type $tpe:\n${lines.mkString("\n")}"

  // ---- style rules, checked against the static shape ------------------------------
  import Shape.*

  private def err(p: List[String], s: Shape, msg: String, hint: String = null) = List(DerivationError(p, s.tpe, msg, Option(hint)))

  private def isSingle(s: Shape) = s match
    case Scalar(_) | Custom(_) | Invalid => true
    case _                               => false

  /** OpenAPI defines styles for one level of nesting only (RFC 6570's explode): an array or
    * object inside another is implementation-defined, and relying on it is NOT RECOMMENDED.
    */
  private val implementationDefined = "OpenAPI leaves its format implementation-defined"

  /** An object whose fields must all be single values. */
  private def checkFlatFields(path: List[String], fs: List[(String, Shape)], style: String): List[DerivationError] = fs.flatMap {
    case (_, s) if isSingle(s) => Nil
    case (k, s) => err(path :+ k, s, s"an array or object field in style=$style: $implementationDefined",
      "send the parameter with content: application/json, or give a ParamEncoder for this field's type")
  }

  private def noArrayOfObjects(shape: Shape, style: String, path: List[String]): List[DerivationError] =
    err(path, shape, s"an array of objects in style=$style: $implementationDefined",
      "send the parameter with content: application/json, or give a ParamEncoder for the item type")

  /** Locations whose styles take a value, an array, or a flat object (path, header). */
  private def checkFlat(shape: Shape, style: String, path: List[String]): List[DerivationError] = shape match
    case Fields(_, fs)     => checkFlatFields(path, fs, style)
    case ObjectItems(_, _) => noArrayOfObjects(shape, style, path)
    case _                 => Nil

  /** The styles of FormStyleFormat, for query parameters and form fields. With explode=true, style=form puts each property under
    * its own name and repeats it for array items; deepObject brackets nested objects and
    * indexes arrays, and form uses the same brackets for a nested object.
    */
  private def checkFormStyle(shape: Shape, style: String, explode: Boolean, path: List[String]): List[DerivationError] =
    (style, shape) match
      case (_, Custom(_) | Invalid)                       => Nil
      case (_, ObjectItems(_, _))                         => noArrayOfObjects(shape, specStyleName(style), path)
      case ("FORM", Fields(_, _)) if explode              => Nil
      case ("FORM", Fields(_, fs))                        =>
        checkFlatFields(path, fs, "form").map(e => e.copy(hint = Some("use explode=true or style=deepObject, or " + e.hint.get)))
      case ("FORM", _)                                    => checkFlat(shape, "form", path)
      case ("SPACEDELIMITED" | "PIPEDELIMITED", Items(_)) => Nil
      case ("SPACEDELIMITED" | "PIPEDELIMITED", Fields(_, fs)) if !explode => checkFlatFields(path, fs, specStyleName(style))
      case ("SPACEDELIMITED" | "PIPEDELIMITED", MapOf(_, v)) if !explode && isSingle(v) => Nil
      case ("SPACEDELIMITED" | "PIPEDELIMITED", _)        => err(path, shape, s"style=${specStyleName(style)} applies to arrays, and to objects with explode=false")
      // explode has no effect for deepObject (OpenAPI 3.2), and false is its default, so a
      // spec that only says style: deepObject passes explode=false
      case ("DEEPOBJECT", Fields(_, _))                 => Nil
      case ("DEEPOBJECT", MapOf(_, v)) if isSingle(v)     => Nil
      case ("DEEPOBJECT", _)                              => err(path, shape, "deepObject applies to objects only")
      case (_, _)                                         => err(path, shape, s"style=${specStyleName(style)} cannot carry this value")

  // ---- the rule chain -------------------------------------------------------------
  /** Derives the encoder of one parameter type: walks it once, node by node, through a fixed
    * chain of rules (named as in Hearth and Kindlings: useImplicitWhenAvailable, handleAs…).
    */
  private final class EncoderDerivation(using val q: Quotes):
    import q.reflect.*

    private val log = collection.mutable.ListBuffer.empty[DerivationError]
    def errors: List[DerivationError] = log.toList

    def showType[T: Type]: String = TypeRepr.of[T].show(using Printer.TypeReprShortCode)
    private def showType(t: TypeRepr): String = t.show(using Printer.TypeReprShortCode)

    private lazy val namedAnnot = Symbol.requiredClass("com.github.plokhotnyuk.jsoniter_scala.macros.named")
    private def typeName(t: TypeRepr): TypeName = TypeName(showType(t))

    private val invalid = DerivedEncoder(Shape.Invalid, _ => '{ ParamValue.Absent }, Some(_ => '{ "" }))

    private def fail(path: List[String], t: TypeRepr, msg: String, hint: String = null): DerivedEncoder =
      log += DerivationError(path, showType(t), msg, Option(hint))
      invalid

    private def scalar(t: TypeRepr, f: Encode[String]): DerivedEncoder =
      DerivedEncoder(Shape.Scalar(typeName(t)), x => '{ ParamValue.Scalar(${ f(x) }) }, Some(f))

    /** Built-in scalars, keyed by class name: a lookup by the type's symbol needs no TypeRepr.of. */
    private val builtInScalars: Map[String, Encode[String]] = Map(
      "java.lang.String"         -> (x => x.asExprOf[String]),
      "scala.Boolean"            -> (x => '{ ${ x.asExprOf[Boolean] }.toString }),
      "scala.Byte"               -> (x => '{ ${ x.asExprOf[Byte] }.toString }),
      "scala.Short"              -> (x => '{ ${ x.asExprOf[Short] }.toString }),
      "scala.Int"                -> (x => '{ ${ x.asExprOf[Int] }.toString }),
      "scala.Long"               -> (x => '{ ${ x.asExprOf[Long] }.toString }),
      "scala.Float"              -> (x => '{ ParamSerializer.plainNumber(${ x.asExprOf[Float] }) }),
      "scala.Double"             -> (x => '{ ParamSerializer.plainNumber(${ x.asExprOf[Double] }) }),
      "scala.math.BigDecimal"    -> (x => '{ ParamSerializer.plainNumber(${ x.asExprOf[BigDecimal] }) }),
      "java.util.UUID"           -> (x => '{ ${ x.asExprOf[java.util.UUID] }.toString }),
      "java.net.URI"             -> (x => '{ ${ x.asExprOf[java.net.URI] }.toString }),
      "java.time.LocalDate"      ->
        (x => '{ java.time.format.DateTimeFormatter.ISO_LOCAL_DATE.format(${ x.asExprOf[java.time.LocalDate] }) }),
      "java.time.OffsetDateTime" ->
        (x => '{ java.time.format.DateTimeFormatter.ISO_OFFSET_DATE_TIME.format(${ x.asExprOf[java.time.OffsetDateTime] }) })
    )

    // Class symbols for the container rules: `derivesFrom` is a flag check, cheaper than `<:<`.
    private lazy val optionSym   = Symbol.requiredClass("scala.Option")
    private lazy val mapSym      = Symbol.requiredClass("scala.collection.Map")
    private lazy val iterableSym = Symbol.requiredClass("scala.collection.Iterable")

    private type Rule = (TypeRepr, List[String], Set[Symbol]) => Option[DerivedEncoder]

    /** Fixed order: the first rule that applies decides. Built-in scalars and Option come
      * before user instances: the implicit search for a ParamEncoder is the costliest step,
      * and these are the most common nodes. Everything else can be given a ParamEncoder.
      */
    private val rules: List[Rule] =
      List(
        useBuiltInSupport,
        handleAsOption,
        useImplicitWhenAvailable,
        handleAsUnion,
        handleAsMap,
        handleAsCollection,
        handleAsEnum,
        handleAsCaseClass,
        handleAsSealed
      )

    def deriveEncoder[T: Type](name: String): DerivedEncoder = deriveRecursively(TypeRepr.of[T], List(name), Set.empty)

    private def deriveRecursively(tpe: TypeRepr, path: List[String], visiting: Set[Symbol]): DerivedEncoder =
      val t = tpe.dealias.widen
      rules.iterator.map(_(t, path, visiting)).collectFirst { case Some(d) => d }
        .getOrElse(fail(path, t, "no rule knows how to send this type as a parameter", s"give a ParamEncoder[${showType(t)}] in scope"))

    /** A part that must be a single value (a map value): the encoder itself, or the problem
      * reported and the stand-in. Not an `Encode` result: a method that returns a context
      * function has all of its body deferred to the call, and the report with it.
      */
    private def requireSingle(d: DerivedEncoder, path: List[String], t: TypeRepr, what: String): DerivedEncoder =
      if d.encodeSingle.isDefined then d
      else
        fail(path, t, s"$what that are arrays or objects: $implementationDefined",
          s"send the parameter with content: application/json, or give a ParamEncoder[${showType(t)}] in scope")

    private def useImplicitWhenAvailable: Rule = (t, path, _) =>
      t.asType match
        case '[a] =>
          Expr.summon[ParamEncoder[a]].map { enc =>
            val where = Expr(path.mkString("."))
            DerivedEncoder(Shape.Custom(typeName(t)),
              x => '{ $enc.encode(${ x.asExprOf[a] }) },
              Some(x => '{ ParamSerializer.expectSingle($enc.encode(${ x.asExprOf[a] }), $where) }))
          }

    private lazy val byteArray = TypeRepr.of[Array[Byte]]

    /** The scalars above, and `format: byte` (`Array[Byte]`), sent as base64 (RFC 4648). */
    private def useBuiltInSupport: Rule = (t, _, _) =>
      t match
        case _: TypeRef            => builtInScalars.get(t.typeSymbol.fullName).map(scalar(t, _))
        case _ if t =:= byteArray =>
          Some(scalar(t, x => '{ java.util.Base64.getEncoder.encodeToString(${ x.asExprOf[Array[Byte]] }) }))
        case _                     => None

    private def typeArg(t: TypeRepr, of: Symbol, i: Int): TypeRepr = t.baseType(of).typeArgs(i)

    /** A union of single values (`String | Int`, `UUID | Status`, a oneOf of primitive types):
      * one value, sent as its branch's type is. Checked in the union's order at runtime, as only
      * the value tells.
      */
    private def handleAsUnion: Rule = (t, path, visiting) =>
      t match
        case _: OrType =>
          val branches = orBranches(t).map(b => b -> deriveRecursively(b, path, visiting))
          branches.collectFirst { case (b, d) if d.encodeSingle.isEmpty => b } match
            case Some(notSingle) =>
              Some(fail(path, t, s"a union with a branch that is not a single value: ${showType(notSingle)}",
                s"give a ParamEncoder[${showType(t)}] in scope"))
            case None =>
              Some(scalar(t, x =>
                branches.foldRight[Expr[String]]('{ throw IllegalArgumentException(s"not a branch of the union: ${$x}") }) {
                  case ((branch, d), otherwise) =>
                    branch.asType match
                      case '[b] => '{ if ${ x }.isInstanceOf[b] then ${ d.encodeSingle.get('{ ${ x }.asInstanceOf[b] }) } else $otherwise }
                }))
        case _ => None

    private def orBranches(t: TypeRepr): List[TypeRepr] = t.dealias match
      case OrType(a, b) => orBranches(a) ++ orBranches(b)
      case other        => List(other.widen)

    private def handleAsOption: Rule = (t, path, visiting) =>
      Option.when(t.derivesFrom(optionSym)) {
        val inner = typeArg(t, optionSym, 0)
        val d     = deriveRecursively(inner, path, visiting)
        inner.asType match
          case '[e] =>
            DerivedEncoder(d.shape,
              x => '{ ${ x.asExprOf[Option[e]] } match
                case Some(v) => ${ d.encode('v) }
                case None    => ParamValue.Absent
              },
              None)
      }

    /** An item's or map value's type without its Option, and whether it had one: a None in an
      * array or a map is left out, as RFC 6570 does with an undefined member (an empty string is
      * a value of its own).
      */
    private def withoutOption(t: TypeRepr): (TypeRepr, Boolean) =
      val item = t.dealias.widen
      if item.derivesFrom(optionSym) then (typeArg(item, optionSym, 0), true) else (t, false)

    private def handleAsMap: Rule = (t, path, visiting) =>
      Option.when(t.derivesFrom(mapSym) && typeArg(t, mapSym, 0) =:= TypeRepr.of[String]) {
        val (v, optional) = withoutOption(typeArg(t, mapSym, 1))
        val p             = path :+ "<value>"
        val d             = deriveRecursively(v, p, visiting)
        val single        = requireSingle(d, p, v, "map values")
        v.asType match
          case '[e] =>
            def entries(x: Expr[Any])(using Quotes): Expr[Seq[(String, e)]] =
              if optional then '{ ${ x.asExprOf[scala.collection.Map[String, Option[e]]] }.toSeq.collect { case (k, Some(v)) => k -> v } }
              else '{ ${ x.asExprOf[scala.collection.Map[String, e]] }.toSeq }
            // not single: already reported by requireSingle; Invalid keeps the style checks quiet
            DerivedEncoder(Shape.MapOf(typeName(t), if d.encodeSingle.isDefined then d.shape else Shape.Invalid),
              x => '{ ParamValue.Fields(${ entries(x) }.map((k, v) => k -> ParamValue.Scalar(${ single.encodeSingle.get('v) }))) },
              None)
      }

    private def handleAsCollection: Rule = (t, path, visiting) =>
      Option.when(t.derivesFrom(iterableSym)) {
        val (elem, optional) = withoutOption(typeArg(t, iterableSym, 0))
        val p                = path :+ "<item>"
        val d                = deriveRecursively(elem, p, visiting)
        elem.asType match
          case '[e] =>
            def items(x: Expr[Any])(using Quotes): Expr[Iterator[e]] =
              if optional then '{ ${ x.asExprOf[Iterable[Option[e]]] }.iterator.flatten }
              else '{ ${ x.asExprOf[Iterable[e]] }.iterator }
            (d.encodeSingle, d.shape) match
              case (Some(str), _) =>
                DerivedEncoder(Shape.Items(typeName(t)),
                  x => '{ ParamValue.Items(${ items(x) }.map(v => ${ str('v) }).toSeq) },
                  None)
              case (None, Shape.Fields(_, _)) =>
                // objects: indexed, so deepObject reads `name[0][field]`
                DerivedEncoder(Shape.ObjectItems(typeName(t), d.shape),
                  x => '{ ParamValue.Fields(${ items(x) }.zipWithIndex.map((v, i) => i.toString -> ${ d.encode('v) }).toSeq) },
                  None)
              case (None, _) =>
                fail(p, elem, s"array items that are arrays or maps: $implementationDefined",
                  s"send the parameter with content: application/json, or give a ParamEncoder[${showType(elem)}] in scope")
      }

    private def handleAsEnum: Rule = (t, path, _) =>
      Option.when(t.typeSymbol.flags.is(Flags.Enum)) {
        t.asType match
          case '[e] =>
            Expr.summon[com.github.plokhotnyuk.jsoniter_scala.core.JsonValueCodec[e]] match
              case Some(codec) => scalar(t, x => '{ ParamSerializer.enumWireValue(${ x.asExprOf[e] })(using $codec) })
              case None        => fail(path, t, "enum has no JsonValueCodec to read its wire value from")
      }

    /** The wire name: jsoniter's @named if present, else the Scala field name. */
    private def fieldName(cls: Symbol, field: Symbol): String =
      val ctorParam = cls.primaryConstructor.paramSymss.flatten.find(_.name == field.name)
      (field.annotations ++ ctorParam.toList.flatMap(_.annotations)).collectFirst {
        case Apply(Select(New(tpt), _), List(Literal(StringConstant(n)))) if tpt.tpe.typeSymbol == namedAnnot => n
      }.getOrElse(field.name)

    private def handleAsCaseClass: Rule = (t, path, visiting) =>
      val cls = t.typeSymbol
      Option.when(cls.isClassDef && cls.flags.is(Flags.Case)) {
        if visiting(cls) then fail(path, t, "recursive type", s"give a ParamEncoder[${showType(t)}] in scope")
        else
          val fs = cls.caseFields.map { f =>
            val wire = fieldName(cls, f)
            (f, wire, deriveRecursively(t.memberType(f), path :+ wire, visiting + cls))
          }
          t.asType match
            case '[c] =>
              DerivedEncoder(
                Shape.Fields(typeName(t), fs.map((_, wire, d) => wire -> d.shape)),
                x => '{
                  val obj: c = ${ x.asExprOf[c] }
                  ParamValue.Fields(${
                    Expr.ofSeq(fs.map((f, wire, d) => '{ ${ Expr(wire) } -> ${ d.encode(selectField('obj, f.name)) } }))
                  })
                },
                None)
      }

    /** oneOf/anyOf models: sent as their JSON, which is what a parameter with `content` carries. */
    private def handleAsSealed: Rule = (t, path, _) =>
      Option.when(t.typeSymbol.flags.is(Flags.Sealed)) {
        t.asType match
          case '[e] =>
            Expr.summon[com.github.plokhotnyuk.jsoniter_scala.core.JsonValueCodec[e]] match
              case Some(codec) => scalar(t, x => '{ ParamSerializer.json(${ x.asExprOf[e] })(using $codec) })
              case None => fail(path, t, "oneOf/anyOf model has no JsonValueCodec to send it as JSON",
                s"give a ParamEncoder[${showType(t)}] in scope")
      }
