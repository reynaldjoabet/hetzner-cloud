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

import com.github.plokhotnyuk.jsoniter_scala.core.{JsonValueCodec, WriterConfig, readFromString, writeToString}
import com.github.plokhotnyuk.jsoniter_scala.macros.JsonCodecMaker
import sttp.model.Uri.QuerySegment

/** A parameter value after encoding, before a style lays it out on the wire. */
enum ParamValue derives CanEqual:
  case Absent
  case Scalar(value: String)
  case Items(values: Seq[String])
  case Fields(fields: Seq[(String, ParamValue)])

/** Provide a given of this to control how a type is sent as a parameter. It is found at every level: for the parameter
  * itself, a field, or a collection element. Two kinds of type are not looked up: the built-in scalars (String,
  * Boolean, Byte, Short, Int, Long, Float, Double, BigDecimal, UUID, URI, LocalDate, OffsetDateTime, and Array[Byte]
  * for `format: byte`, sent as base64), whose wire format the spec's type and format fix, and Option, which only says
  * whether a value is sent.
  */
trait ParamEncoder[T]:
  def encode(value: T): ParamValue

object ParamEncoder:
  def scalar[T](f: T => String): ParamEncoder[T] = v => ParamValue.Scalar(f(v))

/** The small runtime core: serializes an encoded value for one location, by its style and explode. Types that do not
  * fit the style are rejected at compile time. What only the value tells throws an IllegalArgumentException, when the
  * request is built: a NaN or infinite number, a control character in a header, or a user ParamEncoder's output that
  * does not fit the style.
  */
object ParamSerializer:
  import ParamValue.*

  /** A style the location does not allow. The generated code never passes one, and the macro rejects it at compile
    * time: this is for a call written by hand.
    */
  private def styleNotAllowed(style: ParamStyle, allowed: Seq[ParamStyle], location: String): Nothing =
    throw IllegalArgumentException(
      s"style=${style.specName} is not allowed in $location; OpenAPI allows ${allowed.map(_.specName).mkString(", ")}"
    )

  private def requireStyle(style: ParamStyle, allowed: Seq[ParamStyle], location: String): Unit =
    if !allowed.contains(style) then styleNotAllowed(style, allowed, location)

  private val stringCodec: JsonValueCodec[String] = JsonCodecMaker.make

  /** An enum's value as it appears in JSON, without the quotes of a JSON string. */
  def enumWireValue[T: JsonValueCodec](v: T): String = v match
    // a case without parameters is a singleton whose wire value never changes: written once,
    // then read from the cache, as writing and reading back the JSON costs more than the rest
    // of the parameter. The codec is kept with it, so another codec of the type is not misled.
    case singleton: scala.runtime.EnumValue =>
      val codec = summon[JsonValueCodec[T]]
      val cached = enumWireValues.get(singleton)
      if cached != null && (cached._1 eq codec) then cached._2
      else
        val wire = unquoted(writeToString(v))
        enumWireValues.put(singleton, (codec, wire))
        wire
    case _ => unquoted(writeToString(v))

  private val enumWireValues = java.util.concurrent.ConcurrentHashMap[AnyRef, (JsonValueCodec[?], String)]()

  /** A text as a JSON string. */
  def quoted(text: String): String = writeToString(text)(using stringCodec)

  /** The text of a JSON string, and any other JSON as it is. */
  def unquoted(json: String): String =
    if json.startsWith("\"") then readFromString(json)(using stringCodec) else json

  def json[T: JsonValueCodec](v: T): String = writeToString(v)

  private val asciiOnly = WriterConfig.withEscapeUnicode(true)

  /** JSON with every non-ASCII character escaped as `\uXXXX`, for a header value. */
  def asciiJson[T: JsonValueCodec](v: T): String = writeToString(v, asciiOnly)

  /** A number in plain notation (`10000000000`, `0.0000001`), never in scientific notation (`1.0E10`, `1E-7`), which
    * servers that read a plain decimal reject. Values without an exponent keep the form they have (`1.5`, `2.0`). NaN
    * and the infinities are not numbers in JSON or in decimal notation, so they cannot be sent.
    */
  def plainNumber(d: Double): String =
    if d.isNaN || d.isInfinite then throw IllegalArgumentException(s"$d cannot be sent as a number")
    plain(d.toString)

  def plainNumber(f: Float): String =
    if f.isNaN || f.isInfinite then throw IllegalArgumentException(s"$f cannot be sent as a number")
    plain(f.toString)

  def plainNumber(b: BigDecimal): String = b.bigDecimal.toPlainString

  /** A `date-time` (RFC 3339) as ISO_OFFSET_DATE_TIME writes it: seconds always, a fraction without trailing zeros, `Z`
    * or the offset. Written directly, in under half the formatter's time; a year outside 0000-9999, which needs a sign
    * or more digits, is left to the formatter.
    */
  def dateTime(t: java.time.OffsetDateTime): String =
    val year = t.getYear
    if year < 0 || year > 9999 then java.time.format.DateTimeFormatter.ISO_OFFSET_DATE_TIME.format(t)
    else
      val b = new java.lang.StringBuilder(35)
      digits(b, year, 4).append('-')
      digits(b, t.getMonthValue, 2).append('-')
      digits(b, t.getDayOfMonth, 2).append('T')
      digits(b, t.getHour, 2).append(':')
      digits(b, t.getMinute, 2).append(':')
      digits(b, t.getSecond, 2): Unit
      var fraction = t.getNano
      if fraction != 0 then
        var width = 9
        while fraction % 10 == 0 do
          fraction /= 10
          width -= 1
        digits(b.append('.'), fraction, width): Unit
      b.append(t.getOffset.getId).toString

  /** `value`, zero-padded to `width` digits. */
  private def digits(b: java.lang.StringBuilder, value: Int, width: Int): java.lang.StringBuilder =
    var divisor = 1
    var i = 1
    while i < width do
      divisor *= 10
      i += 1
    while divisor > 0 do
      b.append(('0' + value / divisor % 10).toChar)
      divisor /= 10
    b

  private def plain(s: String): String =
    if s.indexOf('E') < 0 then s else java.math.BigDecimal(s).stripTrailingZeros.toPlainString

  def expectSingle(v: ParamValue, where: String): String = v match
    case Scalar(s) => s
    case other     => throw IllegalArgumentException(s"$where: expected a single value, got $other")

  /** Single-valued fields, absent ones dropped, names and values passed through `encode`. */
  private def flatFields(
      where: String,
      fs: Seq[(String, ParamValue)],
      encode: String => String = identity
  ): Seq[(String, String)] =
    fs.collect {
      case (k, Scalar(s))                => encode(k) -> encode(s)
      case (k, other) if other != Absent =>
        throw IllegalArgumentException(s"$where.$k: expected a single value, got $other")
    }

  /** Exploded: `k=v` pairs joined by pairSep; otherwise `k,v,k,v`, as RFC 6570 lists them. */
  private def joinPairs(kvs: Seq[(String, String)], explode: Boolean, keyValueSep: String, pairSep: String): String =
    val b = new java.lang.StringBuilder
    val it = kvs.iterator
    while it.hasNext do
      val (k, s) = it.next()
      b.append(k).append(if explode then keyValueSep else ",").append(s)
      if it.hasNext then b.append(if explode then pairSep else ","): Unit
    b.toString

  /** The items joined by `separator`, each passed through `encode`. */
  private def joinItems(xs: Seq[String], separator: String, encode: String => String): String =
    val b = new java.lang.StringBuilder
    val it = xs.iterator
    while it.hasNext do
      b.append(encode(it.next()))
      if it.hasNext then b.append(separator): Unit
    b.toString

  /** One query or form entry: a single value, or items joined by a delimiter. Kept apart so a query can escape a
    * delimiter inside an item but not the one between items.
    */
  private enum EntryValue:
    case Single(value: String)
    case Delimited(items: Seq[String], delimiter: String)

  private def entries(name: String, v: ParamValue, style: ParamStyle, explode: Boolean): Seq[(String, EntryValue)] =
    v match
      case Absent                                       => Seq.empty
      case Scalar(s)                                    => Seq(name -> EntryValue.Single(s))
      case Items(xs) if xs.isEmpty                      => Seq.empty
      case Items(xs) if explode                         => xs.map(name -> EntryValue.Single(_))
      case Items(xs)                                    => Seq(name -> EntryValue.Delimited(xs, delimiter(style)))
      case Fields(fs) if style == ParamStyle.DEEPOBJECT =>
        deepObjectEntries(name, fs).map((k, s) => k -> EntryValue.Single(s))
      case Fields(fs) if explode => explodedEntries(fs)
      case Fields(fs)            =>
        val kvs = flatFields(name, fs)
        if kvs.isEmpty then Seq.empty
        else Seq(name -> EntryValue.Delimited(kvs.flatMap((k, s) => Seq(k, s)), delimiter(style)))

  /** style=form, explode=true: every property under its own name. An array repeats the name; a nested object, which the
    * spec leaves undefined, uses deepObject's brackets.
    */
  private def explodedEntries(fs: Seq[(String, ParamValue)]): Seq[(String, EntryValue)] =
    fs.flatMap {
      case (k, Absent)     => Seq.empty
      case (k, Scalar(s))  => Seq(k -> EntryValue.Single(s))
      case (k, Items(xs))  => xs.map(k -> EntryValue.Single(_))
      case (k, Fields(nf)) => deepObjectEntries(k, nf).map((kk, s) => kk -> EntryValue.Single(s))
    }

  /** style=deepObject: `name[a][b]=v`; array items are indexed, `name[a][0]=v`. */
  private def deepObjectEntries(prefix: String, fs: Seq[(String, ParamValue)]): Seq[(String, String)] =
    fs.flatMap {
      case (k, Absent)     => Seq.empty
      case (k, Scalar(s))  => Seq(s"$prefix[$k]" -> s)
      case (k, Fields(nf)) => deepObjectEntries(s"$prefix[$k]", nf)
      case (k, Items(xs))  => xs.zipWithIndex.map((x, i) => s"$prefix[$k][$i]" -> x)
    }

  private def delimiter(style: ParamStyle): String = style match
    case ParamStyle.SPACEDELIMITED => " "
    case ParamStyle.PIPEDELIMITED  => "|"
    case _                         => ","

  /** RFC 6570 expansion, which OAS uses for every style, with allowReserved=false (the default): every character but
    * RFC 3986's unreserved ones is percent-encoded, a space as `%20`. So a literal `,` `.` `;` `=` `|` can only be a
    * style's own delimiter, never part of a value.
    */
  private def pctEncode(s: String): String = pctEncodeExcept(s, unreserved, keepEscapes = false)

  /** The ASCII characters a mode leaves as they are: letters, digits and those of `others`. */
  private def asciiSet(others: String): Array[Boolean] =
    val kept = new Array[Boolean](128)
    for c <- ('a' to 'z') ++ ('A' to 'Z') ++ ('0' to '9') ++ others do kept(c) = true
    kept

  private val unreserved = asciiSet("-._~")
  private val reservedKept = asciiSet("-._~:/?#[]@!$&'()*+,;=")

  private def isHexDigit(b: Byte): Boolean =
    (b >= '0' && b <= '9') || (b >= 'a' && b <= 'f') || (b >= 'A' && b <= 'F')

  /** Percent-encodes the UTF-8 bytes of `s`, but for the ASCII characters of `kept` and, with keepEscapes, `%XX`
    * escapes that are there already. A value that needs no escape is returned as it is. Otherwise one pass writes into
    * an array large enough for every byte escaped: a second pass to size it exactly costs more than the bytes it saves.
    */
  private def pctEncodeExcept(s: String, kept: Array[Boolean], keepEscapes: Boolean): String =
    var i = 0
    while i < s.length && { val c = s.charAt(i); c < 128 && kept(c) } do i += 1
    if i == s.length then s
    else
      // the characters before `i` are ASCII: one byte each, at the same index
      val bytes = s.getBytes(java.nio.charset.StandardCharsets.UTF_8)
      val out = new Array[Byte](i + (bytes.length - i) * 3)
      System.arraycopy(bytes, 0, out, 0, i)
      var o = i
      var j = i
      while j < bytes.length do
        val b = bytes(j)
        if (b >= 0 && kept(b)) ||
          (keepEscapes && b == '%' && j + 2 < bytes.length && isHexDigit(bytes(j + 1)) && isHexDigit(bytes(j + 2)))
        then
          out(o) = b
          o += 1
        else
          val c = b & 0xff
          out(o) = '%'
          out(o + 1) = hexDigits(c >> 4)
          out(o + 2) = hexDigits(c & 0xf)
          o += 3
        j += 1
      // every byte written is ASCII, so ISO-8859-1 decodes it as a plain copy
      new String(out, 0, o, java.nio.charset.StandardCharsets.ISO_8859_1)

  private val hexDigits: Array[Byte] = "0123456789ABCDEF".getBytes(java.nio.charset.StandardCharsets.US_ASCII)

  /** allowReserved=true: RFC 6570 reserved expansion. RFC 3986's reserved characters and existing `%XX` escapes pass
    * through unchanged; everything else is encoded as by pctEncode. Only the caller knows which reserved characters are
    * data: OpenAPI leaves it to them to escape those that a query does not allow (`#` `[` `]`) or gives a meaning (`&`
    * `=` `+`), e.g. as `%23`.
    */
  private def pctEncodeAllowingReserved(s: String): String = pctEncodeExcept(s, reservedKept, keepEscapes = true)

  // the encoders as function values, made once rather than on every call that passes one
  private val unreservedEncoder: String => String = pctEncode
  private val reservedEncoder: String => String = pctEncodeAllowingReserved
  private val pathEncoder: String => String = pctEncodePath

  /** Query parameters. */
  def query(
      name: String,
      v: ParamValue,
      style: ParamStyle,
      explode: Boolean,
      allowReserved: Boolean = false
  ): Seq[QuerySegment] =
    requireStyle(style, ParamStyle.inQuery, "a query")
    v match
      // the common cases, kept in this small method so the JIT inlines it into the caller
      case Absent                              => Nil
      case Scalar(s)                           => keyValue(pctEncode(name), encodeValue(s, allowReserved)) :: Nil
      case Items(xs) if explode && xs.nonEmpty =>
        val encodedName = pctEncode(name)
        xs.map(x => keyValue(encodedName, encodeValue(x, allowReserved)))
      case _ => structuredQuery(name, v, style, explode, allowReserved)

  /** Delimited arrays and objects, written straight to segments: names and brackets are encoded part by part, which
    * gives the same text as encoding the whole key, as percent-encoding works byte by byte.
    */
  private def structuredQuery(
      name: String,
      v: ParamValue,
      style: ParamStyle,
      explode: Boolean,
      allowReserved: Boolean
  ): Seq[QuerySegment] =
    val encode = if allowReserved then reservedEncoder else unreservedEncoder
    v match
      case Items(xs) if xs.isEmpty => Nil
      case Items(xs)               => keyValue(pctEncode(name), joinItems(xs, encodedDelimiter(style), encode)) :: Nil
      case Fields(fs) if style == ParamStyle.DEEPOBJECT =>
        val out = List.newBuilder[QuerySegment]
        deepObjectSegments(out, pctEncode(name), fs, encode)
        out.result()
      case Fields(fs) if explode =>
        // style=form: every property under its own name; an array repeats the name, and a nested
        // object, which the spec leaves undefined, uses deepObject's brackets
        val out = List.newBuilder[QuerySegment]
        fs.foreach {
          case (_, Absent)    => ()
          case (k, Scalar(s)) => out += keyValue(pctEncode(k), encode(s))
          case (k, Items(xs)) =>
            val encodedKey = pctEncode(k)
            xs.foreach(x => out += keyValue(encodedKey, encode(x)))
          case (k, Fields(nf)) => deepObjectSegments(out, pctEncode(k), nf, encode)
        }
        out.result()
      case Fields(fs) =>
        val kvs = flatFields(name, fs, encode)
        if kvs.isEmpty then Nil
        else
          keyValue(
            pctEncode(name),
            joinItems(kvs.flatMap((k, s) => k :: s :: Nil), encodedDelimiter(style), identity)
          ) :: Nil
      case _ => Nil // Absent and Scalar are handled by query

  private def encodeValue(s: String, allowReserved: Boolean): String =
    if allowReserved then pctEncodeAllowingReserved(s) else pctEncode(s)

  /** The delimiter between items, as RFC 6570 writes it: `,` as it is, the others percent-encoded. */
  private def encodedDelimiter(style: ParamStyle): String = style match
    case ParamStyle.SPACEDELIMITED => "%20"
    case ParamStyle.PIPEDELIMITED  => "%7C"
    case _                         => ","

  /** style=deepObject: `name[a][b]=v`; array items are indexed, `name[a][0]=v`. */
  private def deepObjectSegments(
      out: collection.mutable.Builder[QuerySegment, ?],
      encodedPrefix: String,
      fs: Seq[(String, ParamValue)],
      encode: String => String
  ): Unit =
    fs.foreach {
      case (_, Absent)     => ()
      case (k, Scalar(s))  => out += keyValue(bracketed(encodedPrefix, pctEncode(k)), encode(s))
      case (k, Fields(nf)) => deepObjectSegments(out, bracketed(encodedPrefix, pctEncode(k)), nf, encode)
      case (k, Items(xs))  =>
        val key = bracketed(encodedPrefix, pctEncode(k))
        val it = xs.iterator
        var i = 0
        while it.hasNext do
          out += keyValue(bracketed(key, Integer.toString(i)), encode(it.next()))
          i += 1
    }

  /** `prefix[key]`, its brackets percent-encoded. */
  private def bracketed(encodedPrefix: String, encodedKey: String): String =
    new java.lang.StringBuilder(encodedPrefix.length + encodedKey.length + 6)
      .append(encodedPrefix)
      .append("%5B")
      .append(encodedKey)
      .append("%5D")
      .toString

  /** A query entry whose name and value are percent-encoded already. The name is encoded like a value, so a space in it
    * is `%20` too, not sttp's `+`.
    */
  private def keyValue(encodedName: String, encodedValue: String): QuerySegment =
    QuerySegment.KeyValue(encodedName, encodedValue, keyEncoding = identity, valueEncoding = identity)

  /** A query parameter with `content: application/json`: the value as JSON, or nothing. */
  def queryJson(name: String, json: Option[String]): Seq[QuerySegment] =
    json match
      case Some(j) => keyValue(pctEncode(name), pctEncode(j)) :: Nil
      case None    => Nil

  /** A header parameter with `content: application/json`: the JSON as is (written ASCII-only). */
  def headerJson(name: String, json: Option[String]): Map[String, String] =
    json.map(name -> _).toMap

  /** A path parameter with `content: application/json`: the JSON as one percent-encoded segment. */
  def pathJson(json: Option[String]): String =
    json.fold("")(pctEncode)

  /** A cookie parameter with `content: application/json`. The spec does not say how to encode it; RFC 6265 does not
    * allow `"` `,` `;` or spaces in a cookie value, so it is percent-encoded.
    */
  def cookieJson(name: String, json: Option[String]): Seq[(String, String)] =
    json.toSeq.map(j => name -> pctEncode(j))

  /** An application/x-www-form-urlencoded body, from the segments of each field: they are encoded already, as in a
    * query.
    */
  def urlencodedBody(fields: Seq[QuerySegment]*): String =
    val b = new java.lang.StringBuilder
    fields.foreach(_.foreach {
      case QuerySegment.KeyValue(name, value, _, _) =>
        if b.length > 0 then b.append('&'): Unit
        b.append(name).append('=').append(value)
      case _ => ()
    })
    b.toString

  /** Fields of a multipart body. */
  def multipart(name: String, v: ParamValue, style: ParamStyle, explode: Boolean): Seq[(String, String)] =
    requireStyle(style, ParamStyle.inFormField, "a form field")
    v match
      // the common cases, without the entries in between
      case Absent               => Nil
      case Scalar(s)            => (name -> s) :: Nil
      case Items(xs) if explode => xs.map(name -> _)
      case _                    =>
        entries(name, v, style, explode).map {
          case (k, EntryValue.Single(s))           => k -> s
          case (k, EntryValue.Delimited(items, d)) => k -> items.mkString(d)
        }

  /** Header parameters: style=simple. Values are sent as they are, not percent-encoded, so a control character (CR and
    * LF above all, which would end the header) is rejected rather than sent. Non-ASCII text is passed on: HTTP only
    * allows it as opaque bytes (RFC 9110 §5.5), so use `content: application/json` for text that may contain it.
    */
  def header(name: String, v: ParamValue, explode: Boolean): Map[String, String] =
    val values = v match
      case Absent                  => Map.empty
      case Scalar(s)               => Map(name -> s)
      case Items(xs) if xs.isEmpty => Map.empty
      case Items(xs)               => Map(name -> xs.mkString(","))
      case Fields(fs)              =>
        val kvs = flatFields(name, fs)
        if kvs.isEmpty then Map.empty else Map(name -> joinPairs(kvs, explode, "=", ","))
    values.foreach { (n, s) =>
      if s.exists(c => (c < ' ' && c != '\t') || c == '\u007f') then
        throw IllegalArgumentException(s"header $n: a header value cannot contain control characters such as CR or LF")
    }
    values

  /** A path value. `.` and `..` are unreserved, so RFC 6570 leaves them as they are, but as a whole segment clients,
    * proxies and servers remove them as dot segments (RFC 3986 §5.2.4) and the request goes to another path. As a value
    * they are sent as `%2E` and `%2E%2E`, the same text by RFC 3986 §2.3. The `.` that label style puts before a value
    * is left alone, as the spec's own examples show it.
    */
  private def pctEncodePath(s: String): String =
    if s == "." || s == ".." then s.replace(".", "%2E") else pctEncode(s)

  /** Path parameters: style=simple, label or matrix, as an already percent-encoded segment. An empty array or object is
    * undefined in RFC 6570 (§2.3), so it expands to nothing: no `.` or `;name=` prefix.
    */
  def path(rawName: String, v: ParamValue, style: ParamStyle, explode: Boolean): String =
    requireStyle(style, ParamStyle.inPath, "a path")
    // each part is encoded as it is written, with no encoded copy of the value in between
    v match
      case Absent                  => ""
      case Items(xs) if xs.isEmpty => ""
      case Scalar(raw)             =>
        val s = pctEncodePath(raw)
        style match
          case ParamStyle.SIMPLE => s
          case ParamStyle.LABEL  => "." + s
          case _                 => if s.isEmpty then ";" + pctEncode(rawName) else ";" + pctEncode(rawName) + "=" + s
      case Items(xs) =>
        style match
          case ParamStyle.SIMPLE => joinItems(xs, ",", pathEncoder)
          case ParamStyle.LABEL  => "." + joinItems(xs, if explode then "." else ",", pathEncoder)
          case _                 =>
            val name = pctEncode(rawName)
            if explode then ";" + name + "=" + joinItems(xs, ";" + name + "=", pathEncoder)
            else ";" + name + "=" + joinItems(xs, ",", pathEncoder)
      case Fields(fs) =>
        val kvs = flatFields(rawName, fs, pathEncoder)
        if kvs.isEmpty then ""
        else
          style match
            case ParamStyle.SIMPLE => joinPairs(kvs, explode, "=", ",")
            case ParamStyle.LABEL  => "." + joinPairs(kvs, explode, "=", ".")
            case _                 =>
              if explode then ";" + joinPairs(kvs, explode = true, "=", ";")
              else ";" + pctEncode(rawName) + "=" + joinPairs(kvs, explode = false, "", "")

  /** Cookie parameters. Their default style, and the only one the parser reads, is `form`: values are percent-encoded
    * as RFC 6570 does (OAS 3.2.0: `greeting=Hello%2C%20world%21`). With explode=true each array item or object property
    * is its own cookie (`color=blue; color=black`), otherwise they are joined with commas into one.
    */
  def cookie(name: String, v: ParamValue, explode: Boolean): Seq[(String, String)] =
    v match
      case Absent                  => Nil
      case Scalar(s)               => (name -> pctEncode(s)) :: Nil
      case Items(xs) if xs.isEmpty => Nil
      case Items(xs) if explode    => xs.map(x => name -> pctEncode(x))
      case Items(xs)               => (name -> joinItems(xs, ",", unreservedEncoder)) :: Nil
      case Fields(fs)              =>
        val kvs = flatFields(name, fs, unreservedEncoder)
        if kvs.isEmpty then Nil
        else if explode then kvs
        else (name -> joinPairs(kvs, explode = false, "", "")) :: Nil
