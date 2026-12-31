package com.tsuo1951.everythingisfast.client.model;

/** Temporary poses for ModelPart.render only. A popped pose may be reused immediately. */
public interface ModelPoseStack {
    void everythingisfast$pushModelPose();
    void everythingisfast$popModelPose();
}
