package com.example.avatar;

public final class AvatarPipelineTest {
    public static void main(String[] args) throws Exception {
        AvatarPipelineService.Images fake = new AvatarPipelineService.Images() {
            public String upload(String file, String filename) { return "uploaded"; }
            public String smartCrop(String image, String aspect) { return "cropped"; }
            public String resize(String image) { return "avatar-webp"; }
            public String updateUser(String userId, String image) { return "updated"; }
        };
        AvatarPipelineService.Result result = new AvatarPipelineService(fake).publish("SELLER-42", "AVATAR_IMAGE");
        if (!"avatar-webp".equals(result.asset().imageId()) || !"avatar-webp".equals(result.orderHandoff().imageId())) throw new AssertionError("handoff must use processed image");
        System.out.println("PASS: processed avatar creates buyer update and order handoff");
    }
}
