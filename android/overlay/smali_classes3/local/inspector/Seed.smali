.class public final Llocal/inspector/Seed;
.super Lte/l;
.implements Lcf/o;
.implements Llocal/inspector/Defaults$Prefs;

.field private store:La6/j;
.field private data:Le6/a;
.field private mode:I
.field private resumed:Z

.method public constructor <init>(La6/j;I)V
    .locals 1
    const/4 v0,2
    invoke-direct {p0,v0},Lte/l;-><init>(I)V
    iput-object p1,p0,Llocal/inspector/Seed;->store:La6/j;
    iput p2,p0,Llocal/inspector/Seed;->mode:I
    return-void
.end method

.method public static start(Landroid/content/Context;)V
    .locals 4
    sput-object p0,Llocal/inspector/Defaults;->app:Landroid/content/Context;
    invoke-static {p0},Lgh/y;->a(Landroid/content/Context;)Ljava/lang/String;
    move-result-object v0
    invoke-virtual {p0},Landroid/content/Context;->getPackageName()Ljava/lang/String;
    move-result-object v1
    invoke-virtual {v1,v0},Ljava/lang/String;->equals(Ljava/lang/Object;)Z
    move-result v0
    if-eqz v0,:end
    const/4 v2,0
    sget-object v0,Lpg/j0;->b:Ld6/a;
    sget-object v1,Lpg/j0;->a:[Lkotlin/reflect/KProperty;
    aget-object v1,v1,v2
    invoke-virtual {v0,p0,v1},Ld6/a;->getValue(Ljava/lang/Object;Lkotlin/reflect/KProperty;)Ljava/lang/Object;
    move-result-object v0
    check-cast v0,La6/j;
    const/4 v3,1
    new-instance v1,Llocal/inspector/Seed;
    invoke-direct {v1,v0,v3},Llocal/inspector/Seed;-><init>(La6/j;I)V
    invoke-static {v1},Lnf/a0;->D(Lcf/o;)Ljava/lang/Object;
    sget-object v0,Llg/v3;->b:Ld6/a;
    sget-object v1,Llg/v3;->a:[Lkotlin/reflect/KProperty;
    aget-object v1,v1,v2
    invoke-virtual {v0,p0,v1},Ld6/a;->getValue(Ljava/lang/Object;Lkotlin/reflect/KProperty;)Ljava/lang/Object;
    move-result-object v0
    check-cast v0,La6/j;
    new-instance v1,Llocal/inspector/Seed;
    invoke-direct {v1,v0,v2},Llocal/inspector/Seed;-><init>(La6/j;I)V
    invoke-static {v1},Lnf/a0;->D(Lcf/o;)Ljava/lang/Object;
    invoke-static {p0}, Llocal/inspector/Daily;->boot(Landroid/content/Context;)V
    :end
    return-void
.end method

.method public static reset(Le6/a;I)V
    .locals 2
    new-instance v0,Llocal/inspector/Seed;
    const/4 v1,0
    invoke-direct {v0,v1,p1},Llocal/inspector/Seed;-><init>(La6/j;I)V
    iput-object p0,v0,Llocal/inspector/Seed;->data:Le6/a;
    invoke-static {v0,p1},Llocal/inspector/Defaults;->apply(Llocal/inspector/Defaults$Prefs;I)V
    return-void
.end method

.method public final invoke(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    .locals 2
    instance-of v0,p1,Le6/a;
    if-eqz v0,:edit
    check-cast p1,Le6/a;
    iget v1,p0,Llocal/inspector/Seed;->mode:I
    invoke-static {p1,v1},Llocal/inspector/Seed;->reset(Le6/a;I)V
    sget-object v0,Lne/c0;->a:Lne/c0;
    return-object v0
    :edit
    iget-object v0,p0,Llocal/inspector/Seed;->store:La6/j;
    check-cast p2,Lkotlin/coroutines/Continuation;
    invoke-static {v0,p0,p2},Lma/v9;->a(La6/j;Lcf/o;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;
    move-result-object v0
    return-object v0
.end method

.method public get(Ljava/lang/String;)Ljava/lang/Object;
    .locals 2
    new-instance v0,Le6/d;
    invoke-direct {v0,p1},Le6/d;-><init>(Ljava/lang/String;)V
    iget-object v1,p0,Llocal/inspector/Seed;->data:Le6/a;
    invoke-virtual {v1,v0},Le6/a;->b(Le6/d;)Ljava/lang/Object;
    move-result-object v0
    return-object v0
.end method

.method public put(Ljava/lang/String;Ljava/lang/Object;)V
    .locals 2
    new-instance v0,Le6/d;
    invoke-direct {v0,p1},Le6/d;-><init>(Ljava/lang/String;)V
    iget-object v1,p0,Llocal/inspector/Seed;->data:Le6/a;
    invoke-virtual {v1,v0,p2},Le6/a;->h(Le6/d;Ljava/lang/Object;)V
    return-void
.end method
.method public constructor <init>(Llocal/inspector/Seed;Lkotlin/coroutines/Continuation;)V
    .locals 1
    const/4 v0,2
    invoke-direct {p0,v0,p2},Lte/l;-><init>(ILkotlin/coroutines/Continuation;)V
    iget-object v0,p1,Llocal/inspector/Seed;->store:La6/j;
    iput-object v0,p0,Llocal/inspector/Seed;->store:La6/j;
    iget v0,p1,Llocal/inspector/Seed;->mode:I
    iput v0,p0,Llocal/inspector/Seed;->mode:I
    return-void
.end method
.method public create(Ljava/lang/Object;Lkotlin/coroutines/Continuation;)Lkotlin/coroutines/Continuation;
    .locals 1
    new-instance v0,Llocal/inspector/Seed;
    invoke-direct {v0,p0,p2},Llocal/inspector/Seed;-><init>(Llocal/inspector/Seed;Lkotlin/coroutines/Continuation;)V
    return-object v0
.end method
.method public invokeSuspend(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 2
    invoke-static {p1},Lne/a;->e(Ljava/lang/Object;)V
    iget-boolean v0,p0,Llocal/inspector/Seed;->resumed:Z
    if-nez v0,:done
    const/4 v0,1
    iput-boolean v0,p0,Llocal/inspector/Seed;->resumed:Z
    iget-object v1,p0,Llocal/inspector/Seed;->store:La6/j;
    invoke-static {v1,p0,p0},Lma/v9;->a(La6/j;Lcf/o;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;
    move-result-object p1
    :done
    return-object p1
.end method
