package com.example.avatar;

public final class AvatarPipelineService {
    public record SellerAsset(String sellerId, String imageId) {}
    public record BuyerUpdate(String sellerId, String imageId) {}
    public record OrderHandoff(String sellerId, String imageId) {}
    public record Result(SellerAsset asset, BuyerUpdate buyerUpdate, OrderHandoff orderHandoff) {}

    interface Images {
        String upload(String file, String filename) throws Exception;
        String smartCrop(String image, String aspect) throws Exception;
        String resize(String image) throws Exception;
        String updateUser(String userId, String image) throws Exception;
    }

    private final Images images;
    public AvatarPipelineService(Images images) { this.images = images; }

    public Result publish(String sellerId, String file) throws Exception {
        String uploaded = images.upload(file, sellerId + "-avatar");
        String cropped = images.smartCrop(uploaded, "1:1");
        String processed = images.resize(cropped);
        if (processed == null || processed.isBlank()) throw new IllegalStateException("processed avatar is required");
        images.updateUser(sellerId, processed);
        return new Result(new SellerAsset(sellerId, processed), new BuyerUpdate(sellerId, processed), new OrderHandoff(sellerId, processed));
    }
}
