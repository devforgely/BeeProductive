package com.devforgely.beeproductive.ui.bee

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import coil3.ImageLoader
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.svg.SvgDecoder
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.devforgely.beeproductive.R
import com.devforgely.beeproductive.core.theme.Cream
import com.devforgely.beeproductive.core.theme.CreamDeep
import com.devforgely.beeproductive.core.theme.HiveInk
import com.devforgely.beeproductive.core.theme.InkSoft
import com.devforgely.beeproductive.core.theme.WaxShadow
import com.devforgely.beeproductive.domain.model.BeePersonality
import com.devforgely.beeproductive.domain.model.Cosmetic
import com.devforgely.beeproductive.domain.model.CosmeticCatalog
import com.devforgely.beeproductive.domain.model.CosmeticKind
import com.devforgely.beeproductive.ui.HiveViewModel

private val PassportPaper = Cream
private val DescriptionInk = Color(0xFFC6A27A)
private val PassportTab = Color(0xFF8C6239)
private val PassportTabDeep = Color(0xFF6A3E10)
private val PassportHeart = Color(0xFFE2556A)
private val PassportWindow = Color(0xFFF6E4C0)
private val CardShape = RoundedCornerShape(32.dp)
private val TrayShape = RoundedCornerShape(28.dp)
private val TileShape = RoundedCornerShape(20.dp)

private enum class PassportPage { About, Personality }

@Composable
fun BeeView(
    onCalendar: () -> Unit = {},
    viewModel: HiveViewModel = hiltViewModel(),
) {
    val snapshot by viewModel.snapshot.collectAsState()
    val prefs by viewModel.prefs.collectAsState()
    val bee = snapshot.bee
    val beeName = bee?.name ?: "Your bee"
    val forages = snapshot.forages.size
    val daysInHive = snapshot.daysInHive
    val humanName = prefs.userName.trim()
    val human = humanName.ifBlank { "You" }
    val owned = CosmeticCatalog.starters + CosmeticCatalog.all.filter { it.id in snapshot.ownedIds }
    val inUse = bee?.shownCosmeticIds().orEmpty()
    var page by remember { mutableStateOf(PassportPage.About) }
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(top = 16.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        PassportCard(
            beeName = beeName,
            gender = passportGender(prefs.pronoun),
            forage = forageLabel(forages),
            bond = bondLabel(snapshot.streak),
            showHeart = snapshot.streak >= 7,
            human = human,
            mark = hiveMark(beeName),
            honey = snapshot.balance,
            energy = snapshot.energyShown,
            milestones = snapshot.milestones.size,
            page = page,
            about = aboutCopy(beeName, humanName.ifBlank { "you" }, daysInHive),
            personality = personalityCopy(beeName, bee?.personality),
            onPage = { page = it },
        )
        StreakCard(
            days = snapshot.streak,
            longest = snapshot.longestStreak,
            canMend = snapshot.repairPlan != null,
            honeyCost = snapshot.repairPlan?.honey ?: 0,
            onCalendar = onCalendar,
            onMend = { viewModel.repair { } },
        )
        CollectionBlock(beeName = beeName, owned = owned, inUse = inUse)
    }
}

@Composable
private fun PassportCard(
    beeName: String,
    gender: String,
    forage: String,
    bond: String,
    showHeart: Boolean,
    human: String,
    mark: String,
    honey: Int,
    energy: Int,
    milestones: Int,
    page: PassportPage,
    about: String,
    personality: String,
    onPage: (PassportPage) -> Unit,
) {
    val entrance = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        entrance.animateTo(1f, tween(durationMillis = 420, easing = FastOutSlowInEasing))
    }
    val progress = entrance.value
    val stamp = ((progress - 0.2f) / 0.8f).coerceIn(0f, 1f)
    Box(
        Modifier
            .fillMaxWidth()
            .padding(top = 14.dp)
            .graphicsLayer {
                alpha = progress
                translationY = (1f - progress) * 18.dp.toPx()
            },
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = 8.dp,
                    shape = CardShape,
                    ambientColor = WaxShadow.copy(alpha = 0.12f),
                    spotColor = WaxShadow.copy(alpha = 0.18f),
                )
                .clip(CardShape)
                .background(PassportPaper),
        ) {
            PassportStamp(
                progress = stamp,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 8.dp, end = 4.dp)
                    .size(128.dp),
            )
            Column(
                Modifier
                    .fillMaxWidth()
                    .padding(start = 18.dp, end = 18.dp, top = 22.dp, bottom = 16.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier
                            .size(96.dp)
                            .clip(RoundedCornerShape(28.dp))
                            .background(PassportWindow),
                        contentAlignment = Alignment.Center,
                    ) {
                        Image(
                            painter = painterResource(R.drawable.bee_avatar),
                            contentDescription = beeName,
                            modifier = Modifier.size(78.dp),
                            contentScale = ContentScale.Fit,
                        )
                    }
                    Column(Modifier.padding(start = 14.dp).weight(1f)) {
                        Text(
                            text = beeName,
                            color = HiveInk,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (gender.isNotBlank()) {
                            Text(
                                text = gender,
                                color = DescriptionInk,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(top = 2.dp),
                            )
                        }
                        Text(
                            text = forage,
                            color = DescriptionInk,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(top = if (gender.isNotBlank()) 0.dp else 2.dp),
                        )
                    }
                }
                Spacer(Modifier.height(16.dp))
                PassportRow("Friendship", bond, heart = showHeart)
                PassportRow("Human", human)
                PassportRow("Hive mark", mark)
                Spacer(Modifier.height(10.dp))
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    PassportStat(R.drawable.honey, honey.toString(), "Honey $honey")
                    PassportStat(R.drawable.energy, energy.toString(), "Energy $energy")
                    PassportStat(R.drawable.star_badge, milestones.toString(), "Milestones $milestones")
                }
                Spacer(Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    PassportPageButton(
                        label = "About",
                        selected = page == PassportPage.About,
                        modifier = Modifier.weight(1f),
                        onClick = { onPage(PassportPage.About) },
                    )
                    PassportPageButton(
                        label = "Personality",
                        selected = page == PassportPage.Personality,
                        modifier = Modifier.weight(1f),
                        onClick = { onPage(PassportPage.Personality) },
                    )
                }
                Spacer(Modifier.height(12.dp))
                AnimatedContent(
                    targetState = page,
                    transitionSpec = {
                        (fadeIn(tween(200, easing = FastOutSlowInEasing)) +
                            slideInVertically(tween(220, easing = FastOutSlowInEasing)) { it / 4 })
                            .togetherWith(
                                fadeOut(tween(140, easing = FastOutLinearInEasing)) +
                                    slideOutVertically(tween(140, easing = FastOutLinearInEasing)) { -it / 5 },
                            )
                            .using(
                                SizeTransform(clip = false) { _, _ ->
                                    tween(220, easing = FastOutSlowInEasing)
                                },
                            )
                    },
                    label = "passport-page",
                ) { selected ->
                    Text(
                        text = if (selected == PassportPage.About) about else personality,
                        color = DescriptionInk,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }
        }
        PassportRibbon(Modifier.align(Alignment.TopCenter).offset(y = (-11).dp))
    }
}

@Composable
private fun PassportRibbon(modifier: Modifier = Modifier) {
    Column(
        modifier
            .width(68.dp)
            .height(20.dp)
            .clip(RoundedCornerShape(topStart = 9.dp, topEnd = 9.dp)),
    ) {
        Box(Modifier.weight(1f).fillMaxWidth().background(PassportTab))
        Box(Modifier.height(5.dp).fillMaxWidth().background(PassportTabDeep))
    }
}

@Composable
private fun PassportStamp(progress: Float, modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(R.drawable.ic_passport_stamp),
        contentDescription = null,
        modifier = modifier.graphicsLayer {
            alpha = 0.22f * progress
            rotationZ = (1f - progress) * -8f
            val settled = 0.86f + 0.14f * progress
            scaleX = settled
            scaleY = settled
        },
    )
}

@Composable
private fun PassportRow(label: String, value: String, heart: Boolean = false) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label.uppercase(),
            modifier = Modifier.weight(0.42f),
            color = DescriptionInk,
            style = MaterialTheme.typography.labelMedium.copy(
                letterSpacing = 0.8.sp,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp,
            ),
        )
        Row(
            Modifier.weight(0.58f),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = value,
                modifier = Modifier.weight(1f, fill = false),
                color = HiveInk,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (heart) {
                Spacer(Modifier.width(4.dp))
                Image(
                    painter = painterResource(R.drawable.ic_heart),
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    colorFilter = ColorFilter.tint(PassportHeart),
                )
            }
        }
    }
}

@Composable
private fun PassportStat(icon: Int, value: String, description: String) {
    Row(
        Modifier.semantics { contentDescription = description },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Image(
            painter = painterResource(icon),
            contentDescription = null,
            modifier = Modifier.size(22.dp),
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = value,
            color = HiveInk,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
private fun PassportPageButton(
    label: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(12.dp)
    val fill by animateColorAsState(
        targetValue = if (selected) PassportTab else Color.Transparent,
        animationSpec = tween(180, easing = FastOutSlowInEasing),
        label = "passport-fill",
    )
    val line by animateColorAsState(
        targetValue = if (selected) PassportTabDeep else DescriptionInk.copy(alpha = 0.85f),
        animationSpec = tween(180, easing = FastOutSlowInEasing),
        label = "passport-line",
    )
    val ink by animateColorAsState(
        targetValue = if (selected) PassportPaper else DescriptionInk,
        animationSpec = tween(180, easing = FastOutSlowInEasing),
        label = "passport-ink",
    )
    Box(
        modifier
            .height(46.dp)
            .clip(shape)
            .background(fill)
            .border(1.5.dp, line, shape)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label.uppercase(),
            color = ink,
            style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 0.8.sp),
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
private fun StreakCard(
    days: Int,
    longest: Int,
    canMend: Boolean,
    honeyCost: Int,
    onCalendar: () -> Unit,
    onMend: () -> Unit,
) {
    Box(
        Modifier
            .fillMaxWidth()
            .shadow(
                elevation = 8.dp,
                shape = CardShape,
                ambientColor = WaxShadow.copy(alpha = 0.12f),
                spotColor = WaxShadow.copy(alpha = 0.18f),
            )
            .clip(CardShape)
            .background(PassportPaper),
    ) {
        Column(Modifier.padding(horizontal = 18.dp, vertical = 16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Row(
                    Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Image(
                        painter = painterResource(R.drawable.ic_streak),
                        contentDescription = null,
                        modifier = Modifier.size(56.dp),
                        contentScale = ContentScale.Fit,
                    )
                    Column(
                        Modifier
                            .padding(start = 2.dp)
                            .offset(x = (-4).dp)
                            .weight(1f),
                        horizontalAlignment = Alignment.Start,
                    ) {
                        Row {
                            Text(
                                text = days.toString(),
                                color = HiveInk,
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                modifier = Modifier.alignByBaseline(),
                            )
                            Text(
                                text = " day streak",
                                color = HiveInk,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                modifier = Modifier
                                    .padding(start = 4.dp)
                                    .alignByBaseline(),
                            )
                        }
                        Text(
                            text = "Longest: $longest days",
                            color = DescriptionInk,
                            style = MaterialTheme.typography.bodyMedium,
                            maxLines = 1,
                        )
                    }
                }
                if (canMend) {
                    Column(
                        Modifier
                            .padding(start = 8.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(role = Role.Button, onClick = onMend)
                            .semantics { contentDescription = "Mend streak for $honeyCost honey" },
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Image(
                            painter = painterResource(R.drawable.hammer),
                            contentDescription = null,
                            modifier = Modifier.size(64.dp),
                        )
                        Text(
                            text = "Mend Streak",
                            color = HiveInk,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(top = 2.dp),
                        )
                        Text(
                            text = "$honeyCost honey",
                            color = DescriptionInk,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
                Image(
                    painter = painterResource(R.drawable.ic_chevron_right),
                    contentDescription = "Calendar",
                    modifier = Modifier
                        .padding(start = 10.dp)
                        .size(28.dp)
                        .clickable(role = Role.Button, onClick = onCalendar),
                )
            }
        }
    }
}

@Composable
private fun CollectionBlock(beeName: String, owned: List<Cosmetic>, inUse: Set<String>) {
    var openShelf by remember { mutableStateOf<String?>(null) }
    val shelves = remember(owned) { collectionShelves(owned) }
    val context = LocalContext.current
    val imageLoader = remember(context) {
        ImageLoader.Builder(context.applicationContext)
            .components { add(SvgDecoder.Factory()) }
            .build()
    }
    val entrance = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        entrance.animateTo(1f, tween(durationMillis = 320, easing = FastOutSlowInEasing))
    }
    val progress = entrance.value
    Column(
        Modifier.graphicsLayer {
            alpha = progress
            translationY = (1f - progress) * 12.dp.toPx()
        },
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text(
            text = "$beeName's collection",
            color = HiveInk,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.ExtraBold,
        )
        if (shelves.isEmpty()) {
            CollectionTray {
                Text(
                    text = "Nothing tucked away yet.",
                    color = HiveInk,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = "Mr.Bramble's shop keeps a few sweet things for honey.",
                    color = InkSoft,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(top = 4.dp),
                )
            }
        } else {
            shelves.forEach { shelf ->
                CollectionShelf(
                    shelf = shelf,
                    inUse = inUse,
                    imageLoader = imageLoader,
                    open = openShelf == shelf.id,
                    onInfo = {
                        openShelf = if (openShelf == shelf.id) null else shelf.id
                    },
                )
            }
        }
    }
}

@Composable
private fun CollectionTray(
    modifier: Modifier = Modifier,
    binderTop: Dp = 14.dp,
    content: @Composable () -> Unit,
) {
    Box(modifier.fillMaxWidth()) {
        Column(
            Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = 8.dp,
                    shape = TrayShape,
                    ambientColor = WaxShadow.copy(alpha = 0.12f),
                    spotColor = WaxShadow.copy(alpha = 0.18f),
                )
                .clip(TrayShape)
                .background(PassportPaper)
                .padding(start = 32.dp, end = 16.dp, top = 16.dp, bottom = 16.dp),
        ) {
            content()
        }
        BoxWithConstraints(
            Modifier
                .matchParentSize()
                .padding(top = binderTop, bottom = 14.dp)
                .clearAndSetSemantics {},
        ) {
            val band = 17.dp
            val minGap = 48.dp
            val count = ((maxHeight + minGap) / (band + minGap)).toInt().coerceIn(2, 5)
            Column(
                Modifier
                    .fillMaxHeight()
                    .offset(x = (-8).dp),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                repeat(count) { BinderRing() }
            }
        }
    }
}

@Composable
private fun BinderRing() {
    val strip = RoundedCornerShape(percent = 50)
    Box(Modifier.size(width = 29.dp, height = 17.dp)) {
        Box(
            Modifier
                .align(Alignment.CenterEnd)
                .size(16.dp)
                .clip(CircleShape)
                .background(HiveInk),
        )
        Column(
            Modifier
                .align(Alignment.CenterStart)
                .width(21.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            MetalStrip(Modifier.fillMaxWidth().height(4.dp), strip)
            MetalStrip(Modifier.fillMaxWidth().height(4.dp), strip)
        }
    }
}

@Composable
private fun MetalStrip(modifier: Modifier, shape: RoundedCornerShape) {
    Box(modifier.clip(shape)) {
        Box(Modifier.matchParentSize().background(Color(0xFF9AA0A8)))
        Box(
            Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.7f)
                .background(Color(0xFFC8CED6)),
        )
    }
}

@Composable
private fun CollectionShelf(
    shelf: Shelf,
    inUse: Set<String>,
    imageLoader: ImageLoader,
    open: Boolean,
    onInfo: () -> Unit,
) {
    CollectionTray(binderTop = 52.dp) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = shelf.title,
                color = HiveInk,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier.weight(1f),
            )
            Image(
                painter = painterResource(R.drawable.ic_info_solid),
                contentDescription = "About ${shelf.title}",
                colorFilter = ColorFilter.tint(HiveInk),
                modifier = Modifier
                    .size(24.dp)
                    .clickable(role = Role.Button, onClick = onInfo),
            )
        }
        AnimatedVisibility(
            visible = open,
            enter = fadeIn(tween(180, easing = FastOutSlowInEasing)) +
                expandVertically(tween(220, easing = FastOutSlowInEasing)),
            exit = fadeOut(tween(120, easing = FastOutLinearInEasing)) +
                shrinkVertically(tween(160, easing = FastOutLinearInEasing)),
        ) {
            Text(
                text = shelf.hint,
                color = DescriptionInk,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(top = 8.dp),
            )
        }
        BoxWithConstraints(
            Modifier
                .fillMaxWidth()
                .padding(top = 14.dp),
        ) {
            val gap = 12.dp
            val count = shelf.items.size
            val tile = if (count > 3) {
                (maxWidth - gap * 2) / 3.15f
            } else {
                (maxWidth - gap * 2 - 1.dp) / 3
            }
            if (count > 3) {
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(gap),
                ) {
                    items(shelf.items, key = { it.id }) { item ->
                        CollectionCard(
                            item = item,
                            inUse = item.id in inUse,
                            imageLoader = imageLoader,
                            tile = tile,
                        )
                    }
                }
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
                    shelf.items.forEach { item ->
                        CollectionCard(
                            item = item,
                            inUse = item.id in inUse,
                            imageLoader = imageLoader,
                            tile = tile,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CollectionCard(
    item: Cosmetic,
    inUse: Boolean,
    imageLoader: ImageLoader,
    tile: Dp,
) {
    Box(
        Modifier
            .padding(top = 2.dp, bottom = 6.dp)
            .size(tile)
            .shadow(
                elevation = 4.dp,
                shape = TileShape,
                ambientColor = WaxShadow.copy(alpha = 0.16f),
                spotColor = WaxShadow.copy(alpha = 0.24f),
            )
            .clip(TileShape)
            .background(CreamDeep)
            .then(if (inUse) Modifier.border(2.5.dp, HiveInk, TileShape) else Modifier)
            .semantics(mergeDescendants = true) {
                contentDescription = if (inUse) "${item.name}, in use" else item.name
            },
        contentAlignment = Alignment.Center,
    ) {
        val assetPath = item.assetPath
        if (!assetPath.isNullOrBlank()) {
            val context = LocalContext.current
            AsyncImage(
                model = ImageRequest.Builder(context)
                    .data("file:///android_asset/$assetPath")
                    .build(),
                contentDescription = null,
                imageLoader = imageLoader,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(14.dp),
                contentScale = ContentScale.Fit,
            )
        }
    }
}

private data class Shelf(
    val id: String,
    val title: String,
    val hint: String,
    val items: List<Cosmetic>,
)

private data class ShelfSpec(
    val id: String,
    val title: String,
    val hint: String,
    val kind: CosmeticKind,
)

private fun collectionShelves(owned: List<Cosmetic>): List<Shelf> {
    val order = listOf(
        ShelfSpec(
            "furniture",
            "Furniture",
            "Beds, doors, windows, and lights for the hive.",
            CosmeticKind.FURNITURE,
        ),
        ShelfSpec(
            "wallpaper",
            "Wallpaper",
            "Paper for the hive walls.",
            CosmeticKind.WALLPAPER,
        ),
        ShelfSpec(
            "flooring",
            "Flooring",
            "Boards and tiles underfoot.",
            CosmeticKind.FLOORING,
        ),
        ShelfSpec(
            "travel",
            "Travel",
            "New places are still on the wing.",
            CosmeticKind.TRAVEL,
        ),
    )
    return order.mapNotNull { spec ->
        val items = owned.filter { it.kind == spec.kind }
        if (items.isEmpty()) null else Shelf(spec.id, spec.title, spec.hint, items)
    }
}

private fun passportGender(pronoun: String): String =
    pronoun.split("/")
        .map { it.trim() }
        .filter { it.isNotEmpty() }
        .joinToString("/") { it.replaceFirstChar { char -> char.uppercase() } }

private fun forageLabel(forages: Int): String = when (forages) {
    0 -> "New to the hive"
    1 -> "1st Forage"
    else -> "$forages Forages"
}

private fun bondLabel(streak: Int): String = when {
    streak >= 21 -> "Besties"
    streak >= 7 -> "Close friends"
    streak >= 1 -> "Friends"
    else -> "New friend"
}

private fun hiveMark(name: String): String {
    val alphabet = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
    val source = name.lowercase().trim().ifBlank { "bee" }
    var hash = 2166136261L
    source.forEach { char ->
        hash = hash xor char.code.toLong()
        hash = (hash * 16777619L) and 0xFFFFFFFFL
    }
    return buildString(9) {
        var value = hash
        repeat(9) {
            append(alphabet[(value % alphabet.length).toInt()])
            value = ((value / 3) + 17 + hash) and 0xFFFFFFFFL
        }
    }
}

private fun aboutCopy(name: String, human: String, days: Int): String = when (days) {
    0 -> "$name just met $human."
    1 -> "$name has been in the hive for a day, keeping $human company."
    else -> "$name and $human have been companions for $days days."
}

private fun personalityCopy(name: String, personality: BeePersonality?): String =
    personality?.let { "$name is ${it.label}. ${it.blurb}" }
        ?: "$name is still settling into the hive."
