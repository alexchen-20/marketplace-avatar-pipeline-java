package com.example.avatar;

import java.net.http.HttpClient;

public final class AvatarPipelineExample {
    public static void main(String[] args) throws Exception {
        String key = System.getenv("INFRAI_API_KEY");
        if (key == null || key.isBlank()) throw new IllegalStateException("INFRAI_API_KEY is required");
        String file = System.getenv("INFRAI_AVATAR_FILE");
        if (file == null || file.isBlank()) throw new IllegalStateException("INFRAI_AVATAR_FILE is required");
        InfraiImageClient client = new InfraiImageClient(key, HttpClient.newHttpClient());
        AvatarPipelineService.Images images = new AvatarPipelineService.Images() {
            public String upload(String file, String filename) throws Exception { return client.upload(file, filename); }
            public String smartCrop(String image, String aspect) throws Exception { return client.smartCrop(image, aspect); }
            public String resize(String image) throws Exception { return client.resize(image); }
            public String updateUser(String userId, String image) throws Exception { return client.updateUser(userId, image); }
        };
        AvatarPipelineService.Result result = new AvatarPipelineService(images).publish("SELLER-42", file);
        System.out.println(result);
    }
}
