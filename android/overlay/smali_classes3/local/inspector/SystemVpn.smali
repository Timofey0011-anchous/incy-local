.class public final Llocal/inspector/SystemVpn;
.super Ljava/lang/Object;
.implements Lcf/a;

.method public constructor <init>()V
    .locals 0
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V
    return-void
.end method

.method public final invoke()Ljava/lang/Object;
    .locals 1
    invoke-static {}, Llocal/inspector/Defaults;->systemVpn()V
    sget-object v0, Lne/c0;->a:Lne/c0;
    return-object v0
.end method
