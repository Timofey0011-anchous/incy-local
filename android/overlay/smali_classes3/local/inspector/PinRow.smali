.class public final Llocal/inspector/PinRow;
.super Ljava/lang/Object;
.implements Lcf/o;

.field public final tint:J

.method public constructor <init>(Ltg/o;)V
    .locals 2
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V
    iget-wide v0, p1, Ltg/o;->b:J
    iput-wide v0, p0, Llocal/inspector/PinRow;->tint:J
    return-void
.end method

.method public final invoke(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    .locals 12
    invoke-static {}, Lma/bd;->a()Lo3/f;
    move-result-object v0
    const-string v1, "Серверы VLESS"
    new-instance v2, Li3/u;
    iget-wide v10, p0, Llocal/inspector/PinRow;->tint:J
    invoke-direct {v2, v10, v11}, Li3/u;-><init>(J)V
    const/4 v3, 0x0
    new-instance v4, Llocal/inspector/PinValue;
    invoke-direct {v4}, Llocal/inspector/PinValue;-><init>()V
    const v5, 0x271da018
    check-cast p1, Ln2/p;
    invoke-static {v5, v4, p1}, Lv2/e;->d(ILne/e;Ln2/p;)Lv2/d;
    move-result-object v4
    const/4 v5, 0x0
    new-instance v6, Llocal/inspector/PinAction;
    invoke-direct {v6}, Llocal/inspector/PinAction;-><init>()V
    move-object v7, p1
    check-cast v7, Ln2/p;
    const/16 v8, 0x6000
    const/16 v9, 0x28
    invoke-static/range {v0 .. v9}, Lwg/e;->i(Lo3/f;Ljava/lang/String;Li3/u;Ljava/lang/String;Lcf/o;Ljava/lang/Boolean;Lcf/a;Ln2/p;II)V
    sget-object v0, Lne/c0;->a:Lne/c0;
    return-object v0
.end method

.method public static applyTheme(Ltg/o;)V
    .locals 8
    iget-wide v6,p0,Ltg/o;->d:J
    invoke-static {v6,v7},Li3/b0;->y(J)I
    move-result v0
    iget-wide v6,p0,Ltg/o;->e:J
    invoke-static {v6,v7},Li3/b0;->y(J)I
    move-result v1
    iget-wide v6,p0,Ltg/o;->h:J
    invoke-static {v6,v7},Li3/b0;->y(J)I
    move-result v2
    iget-wide v6,p0,Ltg/o;->i:J
    invoke-static {v6,v7},Li3/b0;->y(J)I
    move-result v3
    iget-wide v6,p0,Ltg/o;->b:J
    invoke-static {v6,v7},Li3/b0;->y(J)I
    move-result v4
    iget-wide v6,p0,Ltg/o;->p:J
    invoke-static {v6,v7},Li3/b0;->y(J)I
    move-result v5
    invoke-static/range {v0 .. v5},Llocal/inspector/Panel;->palette(IIIIII)V
    return-void
.end method
