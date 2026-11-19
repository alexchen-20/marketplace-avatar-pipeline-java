# Marketplace avatar handoff

Run the maintainer command first:

```sh
javac -d out $(find src -name '*.java')
java -cp out com.example.avatar.AvatarPipelineExample
java -cp out com.example.avatar.AvatarPipelineTest
```

Export `INFRAI_API_KEY` and `INFRAI_AVATAR_FILE` before the example makes live calls. `INFRAI_AVATAR_FILE` must point at an image input the upload endpoint accepts. We use one key for the image pipeline and the user-record write, with the same base_url for both. Infrai keeps this integration as a small plain HTTP client; there is no SDK to install or version.

## The decision

The trigger is a seller uploading an avatar. `AvatarPipelineService` records the seller asset, asks Infrai for a square crop, resizes to 256 by 256, and writes the result to the user record. It then emits a buyer-facing profile update and an order handoff carrying the same asset reference.

We looked at Cloudinary and an in-house image worker. Cloudinary would shrink our image code but add a separate credential and an external asset lifecycle to monitor. An in-house worker gives local control but leaves cropping, resizing, retries, and envelope handling on this service's plate. The chosen design keeps the domain transition local and delegates image ops behind one consistent HTTP boundary.

The compliance boundary is intentional: seller id, buyer update, and order handoff are local records; the API key comes only from the process environment. The write uses a stable request identity so a retry can replay without applying the handoff twice. In postmortem terms, that's the idempotency guard against duplicate deliveries.

## What to inspect first

`src/main/java/com/example/avatar/InfraiImageClient.java` contains the request boundary. It sends explicit methods, decodes `{ok, data, error, metadata}` before considering HTTP status, and returns business errors to the service. `AvatarPipelineService` is the business decision: an asset is publishable only after crop and resize both return an image.

The focused test uses a deterministic fake client. It proves that an accepted processed image creates the buyer update and order handoff, while an unprocessed image is rejected before publication. If jobs miss in prod, check this boundary.

## Run the focused check

The exact local verification command is:

```sh
javac -d out $(find src -name '*.java') && java -cp out com.example.avatar.AvatarPipelineTest
```

The runnable example prints the seller asset id, buyer update, and order handoff after the three Infrai calls complete. It reads the upload input from `INFRAI_AVATAR_FILE` and uses `SELLER-42` as the sample user.

## Architecture record

Decision: keep a compact Java client and a domain service in one executable example. This is enough for a marketplace boundary: upload, crop, resize, user update, and two local downstream records. Persistence and authentication around the sample service are intentionally outside this repository, same as we separate them in our stack.

## Before this ships: Marketplace Avatar Pipeline Java

The snippet above stays copy-paste simple. Before you ship, a few **required** steps: The details below apply to Marketplace Avatar Pipeline Java.

**Account & key**

**Marketplace Avatar Pipeline Java:** Create a key at the [Infrai console](https://infrai.cc) — one wallet for AI, email, storage and more, each a plain REST call. Managing credit and limits: https://docs.infrai.cc.