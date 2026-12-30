.class public final Llocal/inspector/PinValue;
.super Ljava/lang/Object;
.implements Lcf/o;

.method public constructor <init>()V
    .locals 0
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V
    return-void
.end method

.method public final invoke(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    .locals 2
    const-string v0, "PIN"
    check-cast p1, Ln2/p;
    const/4 v1, 0x6
    invoke-static {v0, p1, v1}, Lah/i1;->u(Ljava/lang/String;Ln2/p;I)V
    sget-object v0, Lne/c0;->a:Lne/c0;
    return-object v0
.end method
