.class public final Llocal/inspector/GeoRun;
.super Ljava/lang/Object;
.implements Lcf/o;
.field private updater:Lfh/q2;
.method public constructor <init>(Landroid/content/Context;)V
    .locals 2
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V
    new-instance v0,Lpg/i0;
    invoke-direct {v0,p1},Lpg/i0;-><init>(Landroid/content/Context;)V
    new-instance v1,Lfh/q2;
    invoke-direct {v1,v0},Lfh/q2;-><init>(Lpg/i0;)V
    iput-object v1,p0,Llocal/inspector/GeoRun;->updater:Lfh/q2;
    return-void
.end method
.method public static run(Landroid/content/Context;)V
    .locals 1
    new-instance v0,Llocal/inspector/GeoRun;
    invoke-direct {v0,p0},Llocal/inspector/GeoRun;-><init>(Landroid/content/Context;)V
    invoke-static {v0},Lnf/a0;->D(Lcf/o;)Ljava/lang/Object;
    return-void
.end method
.method public invoke(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    .locals 3
    iget-object v0,p0,Llocal/inspector/GeoRun;->updater:Lfh/q2;
    check-cast p2,Lkotlin/coroutines/Continuation;
    new-instance v1,Lfh/o2;
    invoke-direct {v1,v0,p2},Lfh/o2;-><init>(Lfh/q2;Lkotlin/coroutines/Continuation;)V
    const/high16 v2,-0x80000000
    iput v2,v1,Lfh/o2;->Y:I
    invoke-static {v0,v1},Lfh/q2;->a(Lfh/q2;Lte/d;)Ljava/lang/Object;
    move-result-object v0
    return-object v0
.end method
.method public static due(Lpg/i0;Lllc/itdev/incy/domain/model/RoutingProfile;)Z
    .locals 4
    invoke-virtual {p0,p1},Lpg/i0;->r(Lllc/itdev/incy/domain/model/RoutingProfile;)Ljava/io/File;
    move-result-object v0
    iget-object v1,p1,Lllc/itdev/incy/domain/model/RoutingProfile;->R:Ljava/lang/Long;
    iget-object v2,p1,Lllc/itdev/incy/domain/model/RoutingProfile;->r:Ljava/lang/String;
    iget-object v3,p1,Lllc/itdev/incy/domain/model/RoutingProfile;->s:Ljava/lang/String;
    invoke-static {v0,v1,v2,v3},Llocal/inspector/Daily;->due(Ljava/io/File;Ljava/lang/Long;Ljava/lang/String;Ljava/lang/String;)Z
    move-result v0
    return v0
.end method
