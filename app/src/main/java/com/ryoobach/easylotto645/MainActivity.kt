package com.ryoobach.easylotto645
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.ui.input.pointer.pointerInput
import kotlin.math.abs
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.*
import androidx.compose.ui.res.painterResource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.delay
import org.json.JSONObject
import java.net.URL
import java.net.HttpURLConnection
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

private val cream=Color(0xFFFFF8E8); private val ink=Color(0xFF30291F)
private const val LOTTO_BALL_SIZE=41
private val greetings=listOf("자~ 행운아, 나와라!","오늘은 대박 나는 날!","복덩이 번호 출동!","1등아, 기다려라!","두근두근, 행운 발사!","오늘의 행운은 내 것!")
private val spells=listOf("뿅!","뿅뿅!","얍얍!","뾰로롱~","뚝딱!","뿌슝!","뿌잉뿌잉","짠짠!","슝슝!","호잇!")
private val resultWords=listOf("대박!","잭팟!","두근두근","행운왔니?","당첨됐나?","심봤다!","까꿍!","와르르!","터졌다!","대박확인!")
private data class Game(val nums:List<Int>,val purchaseRound:Int=0,val purchasedAt:Long=0L,val favoriteRound:Int=0){val bought get()=purchaseRound>0}
private data class Draw(val round:Int,val date:String,val nums:List<Int>,val bonus:Int,val winners:Int,val prize:Long,val secondPrize:Long,val thirdPrize:Long,val fourthPrize:Long,val fifthPrize:Long)
private enum class Page{HOME,MAKE,CHECK,FAV,ABOUT}
class MainActivity:ComponentActivity(){override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState);setContent{App()}}}

@Composable private fun App(){
 val ctx=androidx.compose.ui.platform.LocalContext.current; val pref=remember{ctx.getSharedPreferences("lotto645",0)}
 var page by remember{mutableStateOf(Page.HOME)}; var games by remember{mutableStateOf(readGames(pref))}; var fav by remember{mutableStateOf(readFav(pref))}
 var round by remember{mutableIntStateOf(pref.getInt("round",0))}; var latestRound by remember{mutableIntStateOf(pref.getInt("latestRound",pref.getInt("round",0)))}; var draw by remember{mutableStateOf<Draw?>(null)}; var latestDrawDate by remember{mutableStateOf(pref.getString("latestDrawDate","")?: "")}; var lottoReady by remember{mutableStateOf(false)}; var loading by remember{mutableStateOf(false)}; var about by remember{mutableStateOf(false)}
 var salesOpen by remember{mutableStateOf(isSalesOpen())}; var greeting by remember{mutableStateOf(greetings.random())}; var spell by remember{mutableStateOf(spells.random())}; var resultWord by remember{mutableStateOf(resultWords.random())}
 LaunchedEffect(Unit){while(true){val previousLatest=latestRound;val latest=withContext(Dispatchers.IO){Lotto.fetch(null)};if(latest!=null&&latest.round>0&&parseDrawDate(latest.date)!=null){latestRound=latest.round;if(!lottoReady||round==previousLatest+1)round=latest.round+1;latestDrawDate=latest.date;lottoReady=true;pref.edit().putInt("round",round).putInt("latestRound",latest.round).putString("latestDrawDate",latest.date).apply()};salesOpen=isSalesOpen();delay(120_000)}}
 LaunchedEffect(Unit){while(true){salesOpen=isSalesOpen();delay(30_000)}}
 LaunchedEffect(page,round,lottoReady,latestRound){if(page==Page.CHECK){if(!lottoReady){draw=null;loading=true}else if(round>latestRound){draw=null;loading=false}else{loading=true;draw=null;val selected=withContext(Dispatchers.IO){Lotto.fetch(round)};draw=selected?.takeIf{it.round==round};loading=false}}}
 MaterialTheme(colorScheme=lightColorScheme(primary=Color(0xFFE6A800),background=cream,surface=Color.White)){
 Surface(Modifier.fillMaxSize(),color=cream){Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().padding(horizontal=17.dp)){
 Box(Modifier.weight(1f).pointerInput(page){var drag=0f;detectHorizontalDragGestures(onHorizontalDrag={_,amount->drag+=amount},onDragEnd={if(abs(drag)>70f){val order=listOf(Page.HOME,Page.MAKE,Page.CHECK,Page.FAV);val index=order.indexOf(page);if(index>=0){val next=(index+(if(drag<0)1 else -1)).coerceIn(0,order.lastIndex);if(order[next]==Page.CHECK&&lottoReady){round=latestRound+1;pref.edit().putInt("round",round).apply()};page=order[next]}};drag=0f})}){
 when(page){
 Page.HOME->Home(greeting,{target->if(target==Page.CHECK&&lottoReady){round=latestRound+1;pref.edit().putInt("round",round).apply()};page=target},{page=Page.ABOUT})
 Page.MAKE->MakePage(games,fav,spell,if(lottoReady)latestRound+1 else null,if(lottoReady)nextDrawDate(latestDrawDate) else "",salesOpen,{page=Page.HOME},{if(lottoReady&&salesOpen){games=generate()+games.filter{it.bought};spell=spells.random();writeGames(pref,games)}},{g->if(lottoReady&&salesOpen){games=buyGame(games,g,latestRound+1);writeGames(pref,games)}},{batch->if(lottoReady&&salesOpen){batch.forEach{g->games=markGamePurchased(games,g,latestRound+1)};writeGames(pref,games)}},{g->fav=toggle(fav,g,if(lottoReady)latestRound+1 else 0);writeFav(pref,fav)})
 Page.FAV->FavPage(fav,games,latestRound+1,latestDrawDate,{page=Page.HOME},{g->games=buyGame(games,g,latestRound+1);writeGames(pref,games)},{g->fav=fav.filterNot{it.nums==g.nums};writeFav(pref,fav)})
 Page.CHECK->ResultPage(draw?.takeIf{it.round==round},round,latestRound,lottoReady,loading,resultWord,fav,games.filter{it.purchaseRound==round},nextDrawDate(latestDrawDate),{page=Page.HOME},{d->round=(round+d).coerceIn(1,latestRound+1);pref.edit().putInt("round",round).apply()},{g->games=buyGame(games,g,round);writeGames(pref,games)},{g->fav=toggle(fav,g,latestRound+1);writeFav(pref,fav)})
 Page.ABOUT->AboutPage({page=Page.HOME})
 }
 }
 Row(Modifier.fillMaxWidth().padding(top=3.dp,bottom=5.dp),horizontalArrangement=Arrangement.Center,verticalAlignment=Alignment.CenterVertically){CreatorLogo(25);Spacer(Modifier.width(7.dp));Text("Ryoo Jaesang & 최피디",fontSize=12.sp,fontWeight=FontWeight.Bold,color=ink)}
 }}
}

}

@Composable private fun Brand(size:Int){Image(painter=painterResource(R.drawable.app_icon),contentDescription="Easy Lotto645",modifier=Modifier.size(size.dp))}
@Composable private fun CreatorLogo(size:Int){Image(painter=painterResource(R.drawable.js_chatgpt_logo),contentDescription="JS and ChatGPT creator logo",modifier=Modifier.size(size.dp))}
@Composable private fun AnimatedOddsBrand(size:Int,onFinish:()->Unit){
 var odds by remember{mutableStateOf("8,145,060")}
 var finished by remember{mutableStateOf(false)}
 LaunchedEffect(Unit){
  delay(450)
  for(step in 1..80){
   val remaining=(8145060.0*(1.0-step/80.0)).toLong().coerceAtLeast(1L)
   odds=remaining.toString().reversed().chunked(3).joinToString(",").reversed()
   delay(28)
  }
  odds="1"
  finished=true
  onFinish()
 }
 val fontSize=(size*(if(finished)0.40f else (0.19f+(9-odds.length.coerceAtMost(9))*0.032f))).sp
 Box(Modifier.size(size.dp),contentAlignment=Alignment.Center){
  Image(painter=painterResource(R.drawable.app_icon),contentDescription="로또 당첨 확률 아이콘",modifier=Modifier.fillMaxSize())
  Box(Modifier.align(Alignment.Center).fillMaxWidth(.96f).fillMaxHeight(.42f).offset(y=(size*.14f).dp).clip(RoundedCornerShape((size*.12f).dp)).background(Brush.verticalGradient(listOf(Color(0xFFFFD21A),Color(0xFFFFA500),Color(0xFFFF8A00)))),contentAlignment=Alignment.Center){
   Text(odds,fontSize=fontSize,fontFamily=FontFamily(Font(R.font.bungee_regular)),fontWeight=FontWeight.Black,letterSpacing=(-.7).sp,color=Color(0xFFFFFDF5),style=TextStyle(drawStyle=Stroke(width=3.5f),shadow=Shadow(Color(0xFF101018),Offset(1.5f,2f),2.5f)),maxLines=1,softWrap=false)
   Text(odds,fontSize=fontSize,fontFamily=FontFamily(Font(R.font.bungee_regular)),fontWeight=FontWeight.Black,letterSpacing=(-.7).sp,color=Color(0xFFFFFDF5),style=TextStyle(shadow=Shadow(Color(0xFF101018),Offset(1.5f,2f),2.5f)),maxLines=1,softWrap=false)
  }
 }
}
@Composable private fun Home(greeting:String,open:(Page)->Unit,about:()->Unit){
 var celebration by remember{mutableStateOf(false)}
 Column(Modifier.fillMaxSize(),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(13.dp)){
  Spacer(Modifier.height(22.dp))
  Row(verticalAlignment=Alignment.CenterVertically){AnimatedOddsBrand(88){celebration=true};Spacer(Modifier.width(13.dp));Column { Text("Easy Lotto645",fontSize=29.sp,fontWeight=FontWeight.Black,color=ink);Text("개발일 2026.12.03 · 버전 1.25",fontSize=11.sp,color=Color.Gray) }}
  Text(if(celebration)"오늘은 내가 1등!" else greeting,fontSize=21.sp,fontWeight=FontWeight.Bold,color=Color(0xFF78531A),textAlign=TextAlign.Center)
  val items=listOf(Triple("뿅뿅!","다가오는 회차 게임 만들기",Page.MAKE),Triple("두근두근","회차별 구매 게임·당첨 확인",Page.CHECK),Triple("즐겨찾기","내가 찜한 번호",Page.FAV))
  items.forEach{item->Card(Modifier.fillMaxWidth().height(112.dp).clickable{open(item.third)},shape=RoundedCornerShape(21.dp),colors=CardDefaults.cardColors(containerColor=tile(item.third))){Column(Modifier.fillMaxSize().padding(11.dp),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.Center){Text(item.first,fontSize=24.sp,fontWeight=FontWeight.ExtraBold,color=ink);Spacer(Modifier.height(7.dp));Text(item.second,fontSize=12.sp,color=ink,textAlign=TextAlign.Center)}}}
  Spacer(Modifier.weight(1f))
 }
}
@Composable private fun AboutPage(back:()->Unit){Column(Modifier.fillMaxSize(),horizontalAlignment=Alignment.CenterHorizontally){Header("앱 정보",back);Spacer(Modifier.height(28.dp));Brand(100);Text("Easy Lotto645",fontSize=25.sp,fontWeight=FontWeight.Bold,color=ink);Text("개발일 2026.12.03 · 버전 1.25",fontSize=12.sp,color=Color.Gray);Spacer(Modifier.height(24.dp))}}
private fun tile(p:Page)=when(p){Page.MAKE->Color(0xFFFFE19A);Page.CHECK->Color(0xFFFFE0DF);Page.FAV->Color(0xFFDDF1D8);else->Color.White}
@Composable private fun Header(t:String,back:()->Unit){Row(Modifier.fillMaxWidth().padding(vertical=1.dp),verticalAlignment=Alignment.CenterVertically){IconButton(onClick=back,modifier=Modifier.size(36.dp)){Icon(Icons.Default.ArrowBack,"뒤로",modifier=Modifier.size(20.dp))};Text(t,fontSize=22.sp,fontWeight=FontWeight.Bold,color=ink)}}
@OptIn(ExperimentalFoundationApi::class)
@Composable private fun GameRow(i:Int,g:Game,onBuy:()->Unit,onFavorite:()->Unit,onDelete:()->Unit={},favoriteMode:Boolean=false,compact:Boolean=false,isFavorite:Boolean=false,showFavoriteMarker:Boolean=true,showPurchaseMarker:Boolean=true,statusRound:Int=0,purchaseEnabled:Boolean=true){
 var menu by remember{mutableStateOf(false)}
 Box(Modifier.fillMaxWidth().combinedClickable(onClick={},onLongClick={menu=true})){
  Card(Modifier.fillMaxWidth().padding(vertical=0.dp),shape=RoundedCornerShape(15.dp)){Row(Modifier.fillMaxWidth().padding(horizontal=4.dp,vertical=2.dp),verticalAlignment=Alignment.CenterVertically){Text("%02d".format(i),modifier=Modifier.width(20.dp),fontSize=if(compact)10.sp else 13.sp,fontWeight=FontWeight.Bold,color=Color(0xFF80622B));Column(Modifier.width(44.dp),verticalArrangement=Arrangement.Center){Text(if(showPurchaseMarker&&g.bought&&(statusRound==0||g.purchaseRound==statusRound))"구매" else " ",fontSize=8.sp,lineHeight=10.sp,fontWeight=FontWeight.Bold,color=Color(0xFF2D7B3D),maxLines=1);Text(if(isFavorite&&showFavoriteMarker)"즐겨찾기" else " ",fontSize=8.sp,lineHeight=10.sp,fontWeight=FontWeight.Bold,color=Color(0xFFD04B63),maxLines=1)};Row(Modifier.weight(1f),horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=Alignment.CenterVertically){g.nums.forEach{Ball(it,LOTTO_BALL_SIZE)}}}}
  DropdownMenu(expanded=menu,onDismissRequest={menu=false}){
   DropdownMenuItem(text={Text(if(g.bought&&(statusRound==0||g.purchaseRound==statusRound))"구매취소" else "구매")},enabled=purchaseEnabled,onClick={menu=false;onBuy()})
   DropdownMenuItem(text={Text(if(favoriteMode)"즐겨찾기 삭제" else "즐겨찾기")},onClick={menu=false;if(favoriteMode)onDelete() else onFavorite()})
  }
 }
}
@Composable private fun MakePage(gs:List<Game>,fav:List<Game>,spell:String,statusRound:Int?,upcomingDate:String,salesOpen:Boolean,back:()->Unit,make:()->Unit,buy:(Game)->Unit,buyAll:(List<Game>)->Unit,favorite:(Game)->Unit){
 val generated=if(statusRound!=null)gs.take(10) else emptyList()
 Column(Modifier.fillMaxSize()){
  Header("뿅뿅!",back)
  if(statusRound==null){
   Text("추첨 회차 정보를 확인하고 있습니다.",Modifier.fillMaxWidth().padding(vertical=22.dp),textAlign=TextAlign.Center,fontSize=15.sp,color=Color.Gray)
  }else{
   Text("제${statusRound}회차",Modifier.fillMaxWidth(),textAlign=TextAlign.Center,fontSize=20.sp,fontWeight=FontWeight.Bold,color=ink)
   Text("$upcomingDate 추첨",Modifier.fillMaxWidth(),textAlign=TextAlign.Center,color=Color.Gray,fontSize=14.sp)
  }
  Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(8.dp)){
   Button(onClick=make,enabled=statusRound!=null&&salesOpen,modifier=Modifier.weight(1f).height(40.dp),contentPadding=PaddingValues(2.dp)){Text("10게임 만들기",fontSize=13.sp,maxLines=1)}
   Button(onClick={buyAll(generated)},enabled=statusRound!=null&&salesOpen&&generated.isNotEmpty(),modifier=Modifier.weight(1f).height(40.dp),contentPadding=PaddingValues(2.dp)){Text("일괄 구매",fontSize=13.sp,maxLines=1)}
  }
  if(!salesOpen)Text("현재는 로또 판매 마감 시간입니다. 다음 판매는 일요일 오전 6시에 시작됩니다.",Modifier.fillMaxWidth().padding(vertical=6.dp),textAlign=TextAlign.Center,fontSize=12.sp,color=Color(0xFFB05B00))
  Spacer(Modifier.height(3.dp))
  Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(1.dp)){
   generated.forEachIndexed{i,g->
    if(i>0&&i%5==0)Spacer(Modifier.height(7.dp))
    val purchased=gs.any{it.nums==g.nums&&it.purchaseRound==statusRound}
    val shown=if(purchased)g.copy(purchaseRound=statusRound!!)else g
    GameRow(i+1,shown,{buy(g)},{favorite(g)},compact=true,isFavorite=fav.any{it.nums==g.nums},statusRound=statusRound!!,purchaseEnabled=salesOpen)
   }
  }
  Text("번호 조합을 길게 누른 뒤 구매를 선택하세요.",fontSize=10.sp,color=Color.Gray,modifier=Modifier.align(Alignment.CenterHorizontally))
 }
}
@Composable private fun BuyPage(gs:List<Game>,fav:List<Game>,round:Int,maxRound:Int,drawDate:String,back:()->Unit,move:(Int)->Unit,buy:(Game)->Unit,favorite:(Game)->Unit){
 val bought=gs.filter{it.bought};val shown=round
 Column(Modifier.fillMaxSize()){Header("구매 이력",back);Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.Center,verticalAlignment=Alignment.CenterVertically){IconButton(onClick={move(-1)},enabled=shown>1){Icon(Icons.Default.KeyboardArrowUp,"이전 회차")};Text("제${shown}회",fontSize=19.sp,fontWeight=FontWeight.Bold);IconButton(onClick={move(1)},enabled=shown<maxRound){Icon(Icons.Default.KeyboardArrowDown,"다음 회차")}}
 Text(if(drawDate.isBlank())"추첨일 확인 중" else "$drawDate 추첨",Modifier.fillMaxWidth(),textAlign=TextAlign.Center,color=Color.Gray,fontSize=13.sp)
 val list=bought.filter{it.purchaseRound==shown};if(list.isEmpty())Text("이 회차의 구매 내역이 없습니다.",Modifier.fillMaxWidth().padding(20.dp),textAlign=TextAlign.Center,color=Color.Gray)
 Column(Modifier.weight(1f).verticalScroll(rememberScrollState())){list.forEachIndexed{i,g->if(i>0&&i%5==0)Spacer(Modifier.height(7.dp));GameRow(i+1,g,{buy(g)},{favorite(g)},{},isFavorite=fav.any{it.nums==g.nums},showPurchaseMarker=false,statusRound=shown)}}
 Text("번호 조합을 길게 누르면 구매 또는 즐겨찾기",fontSize=10.sp,color=Color.Gray,modifier=Modifier.align(Alignment.CenterHorizontally))}
}
@Composable private fun FavPage(gs:List<Game>,allGames:List<Game>,statusRound:Int,latestDrawDate:String,back:()->Unit,buy:(Game)->Unit,remove:(Game)->Unit){
 Column(Modifier.fillMaxSize()){Header("즐겨찾기",back);if(gs.isEmpty())Text("아직 즐겨찾기한 번호가 없습니다.",Modifier.fillMaxWidth().padding(25.dp),textAlign=TextAlign.Center);Column(Modifier.weight(1f).verticalScroll(rememberScrollState())){gs.forEachIndexed{i,g->if(i>0&&i%5==0)Spacer(Modifier.height(7.dp));val purchase=allGames.lastOrNull{it.nums==g.nums&&it.bought};val shown=if(purchase!=null)g.copy(purchaseRound=purchase.purchaseRound,purchasedAt=purchase.purchasedAt)else g;val purchaseTagActive=purchase!=null&&purchase.purchaseRound==statusRound&&isPurchaseTagActive(latestDrawDate);GameRow(i+1,shown,{buy(g)},{},{remove(g)},favoriteMode=true,isFavorite=true,showFavoriteMarker=false,showPurchaseMarker=purchaseTagActive,statusRound=statusRound)}};Text("번호 조합을 길게 누르면 구매 또는 삭제",fontSize=10.sp,color=Color.Gray,modifier=Modifier.align(Alignment.CenterHorizontally))}
}
@Composable private fun Ball(n:Int,size:Int=LOTTO_BALL_SIZE){val c=when(n){in 1..10->Color(0xFFFBC52D);in 11..20->Color(0xFF4C9BE8);in 21..30->Color(0xFFE85B55);in 31..40->Color(0xFF9DA2A8);else->Color(0xFF65B879)};Box(Modifier.size(size.dp).clip(CircleShape).background(c),contentAlignment=Alignment.Center){Text(n.toString(),fontSize=(size*.36f).sp,fontWeight=FontWeight.Bold,color=Color.White)}}
private fun prizeFor(g:Game,d:Draw):Pair<Int,Long>? {
 val matched=g.nums.count{it in d.nums}
 val hasBonus=d.bonus in g.nums
 return when {
  matched==6 -> 1 to d.prize
  matched==5&&hasBonus -> 2 to d.secondPrize
  matched==5 -> 3 to d.thirdPrize
  matched==4 -> 4 to d.fourthPrize
  matched==3 -> 5 to d.fifthPrize
  else -> null
 }
}
private fun money(v:Long)=java.text.NumberFormat.getNumberInstance(Locale.KOREA).format(v)+"원"
private val noPurchaseWords=listOf(
 "아! 아까비, 내가 샀더라면…… 번호 감이 왔었는데!",
 "이런, 구경만 했네! 다음엔 행운을 꼭 잡아보자고!",
 "헉! 내 촉은 좋았는데 구매 버튼을 안 눌렀잖아!",
 "아이고 배 아파라! 다음 회차엔 나도 도전이다!",
 "번호는 내 마음을 읽었는데 지갑이 못 따라왔네!",
 "구경은 1등인데 구매는 0등이었구먼!"
)
private fun stableWord(words:List<String>,seed:Long)=words[java.util.Random(seed).nextInt(words.size)]
private fun gameResultComment(result:Pair<Int,Long>?,round:Int,game:Game):String {
 val words=when(result?.first) {
  1 -> listOf("이게 꿈이야 생시야?! 오늘부터 꽃길만 걷자!","최피디야, 일단 심호흡부터 하자!","내 번호가 일을 냈다! 세상에 이런 일이!","오늘부턴 나를 로또계의 전설이라 불러라!","통장아 비워둬라, 손님 오신다!","이제 소원은 천천히 생각해도 되겠네!","혹시 몰라, 당첨 번호 다시 세어보자!","세상이 갑자기 장밋빛으로 보이네!","드디어 운명의 번호를 만났구나!","오늘은 잠 못 자도 행복하겠다!")
  2 -> listOf("잠깐만! 이게 진짜야? 심장아 진정해!","와아! 2등이다! 1등이 코앞이었잖아!","아깝지만 이 정도면 동네 잔치감이지!","내 촉이 거의 신내림 수준이었어!","최피디야, 축하 현수막 준비해!","이제 운이 내 편을 들기 시작했네!","1등만큼은 아니어도 어깨가 으쓱!","오늘은 내가 주인공이다!")
  3 -> listOf("대박! 3등이면 오늘 어깨 좀 펴도 되겠어!","오호라, 제법 큰 행운이 찾아왔네!","이 정도면 번호 고르는 실력 인정이지!","행운아, 다음엔 한 칸만 더 가자!","내 촉이 드디어 월급값을 했구나!","오늘 저녁 반찬은 특별식이다!","기분이 좋아서 발걸음이 가볍겠어!","로또 여신이 눈인사를 했나 봐!")
  4 -> listOf("이야! 드디어 로또가 내 마음을 알아주는구나!","4등이면 제법 폼 나는데?","번호 보는 눈이 살아 있네 살아 있어!","작은 대박이 슬며시 문을 두드렸어!","이제 3등까지 한 걸음만 더!","오늘은 괜히 콧노래가 나오네!","행운이 살짝 어깨를 툭 쳤구나!","오호~ 이 정도면 자랑 한 번 해야지!")
  5 -> listOf("오예~ 5등! 작은 행운도 소중하지!","오호! 여기저기서 작은 행운이 터졌네!","꽝은 면했다! 오늘은 라면에 계란 추가!","작지만 반가운 선물 도착이요!","행운이 맛보기로 먼저 왔구나!","커피 한 잔 값은 하늘이 주셨네!","5등도 당첨은 당첨! 박수 짝짝!","다음엔 숫자 세 개 말고 여섯 개 가자!")
  else -> listOf("아이고야, 번호들이 오늘 단체로 외출했나 봐.","괜찮아! 다음 회차엔 번호들이 정신 차리겠지!","로또야, 나랑 밀당 그만하고 당첨 좀 줘!","오늘은 꽝이지만 내일은 대박일 수도!","내 번호들아, 왜 서로 모른 척했니?","아이고, 복이 옆집으로 놀러 갔나 봐!","이번엔 연습 경기였다고 치자고!","괜찮아, 희망 회로는 아직 돌아간다!")
 }
 val seed=round.toLong()*1000003L+game.nums.hashCode().toLong()*31L+(result?.first?:0)
 return stableWord(words,seed)
}
private fun overallResultComment(bestRank:Int?,winningCount:Int,purchasedCount:Int,round:Int):String {
 val words=when {
  bestRank==1 -> listOf("최피디야! 우리 이제 뭐부터 해야 하니?!","잠깐, 1등 맞지? 나 지금 손이 떨린다!","오늘부터 인생 2막이다! 축하 파티 열자!","세상에나! 우리 드디어 해냈다!","이제 계획표보다 여행 가방부터 챙길까?","꿈이면 깨우지 마라, 제발!")
  bestRank==2 -> listOf("2등이라고?! 심장아, 아직 뛰고 있지?","와아! 1등 바로 아래까지 왔잖아!","이 정도면 행운이 우리 집 주소를 외웠네!","최피디야, 축하 박수 크게 한 번!","아쉽지만 이건 정말 대단한 결과야!","오늘은 기분 좋게 어깨 쫙 펴자!")
  bestRank==3 -> listOf("3등이라니! 오늘은 내가 동네 자랑이다!","제법 묵직한 행운이 찾아왔구나!","이제 로또가 우리 마음을 알아주네!","대박 기운이 슬슬 올라오고 있어!","최피디야, 다음엔 한 단계 더 가보자!")
  bestRank==4 -> listOf("이야! 드디어 로또가 내 마음을 알아주는구나!","4등 당첨! 오늘은 괜히 폼 잡아도 되겠어!","행운이 문 앞까지 찾아왔네!","이 정도면 번호 고르는 감이 살아 있지!","작은 잭팟의 기운이 느껴진다!")
  bestRank==5 && winningCount>=3 -> listOf("오호! 여기저기서 작은 행운이 터졌네!","5등이 줄줄이네! 당첨 도장 찍는 날이다!","작은 행운들이 단체로 찾아왔구나!","이 정도면 행운의 씨앗을 뿌린 보람이 있네!","여러 게임이 웃어주니 나도 웃음이 절로!")
  bestRank==5 -> listOf("오예! 적어도 한 게임은 나를 알아봤네!","5등 당첨! 작은 행운도 놓치지 말자!","꽝은 면했다! 오늘 커피는 당첨금으로!","행운이 살짝 손을 흔들고 갔구나!","작지만 반가운 선물이 도착했네!")
  else -> listOf("아이고야! ${purchasedCount}게임이나 샀는데 복이 어디로 도망갔지?","오늘은 번호들이 단체로 파업했나 봐!","최피디야, 다음 회차엔 번호 좀 잘 부탁해!","이 많은 게임이 전부 숨바꼭질이라니!","괜찮아, 다음엔 행운이 한꺼번에 오겠지!","지갑은 가벼워졌지만 희망은 무겁게 간다!","이번 회차는 예고편이었어, 본편은 다음에!","복아, 길 잃었으면 우리 집으로 와라!")
 }
 return stableWord(words,round.toLong()*1000033L+(bestRank?:0)*97L+winningCount*13L+purchasedCount)
}
@Composable private fun ResultPage(d:Draw?,round:Int,latestRound:Int,ready:Boolean,loading:Boolean,word:String,fav:List<Game>,purchased:List<Game>,upcomingDate:String,back:()->Unit,move:(Int)->Unit,buy:(Game)->Unit,favorite:(Game)->Unit){
 val groups=purchased.chunked(5)
 val results=if(d!=null)purchased.map{it to prizeFor(it,d)} else emptyList()
 val wins=results.mapNotNull{it.second}
 val totalPrize=wins.sumOf{it.second}
 val bestRank=wins.minOfOrNull{it.first}
 Column(Modifier.fillMaxSize()){
  Header(word,back)
  if(!ready){
   Text("공식 추첨 회차 정보를 확인하고 있습니다.",Modifier.fillMaxWidth().padding(vertical=22.dp),textAlign=TextAlign.Center,color=Color.Gray)
  }else{
   Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.Center,verticalAlignment=Alignment.CenterVertically){
    IconButton(onClick={move(-1)},enabled=round>1){Icon(Icons.Default.KeyboardArrowUp,"이전 회차")}
    Text("제${round}회차",fontSize=20.sp,fontWeight=FontWeight.Bold,color=ink)
    IconButton(onClick={move(1)},enabled=round<latestRound+1){Icon(Icons.Default.KeyboardArrowDown,"다음 회차")}
   }
   Text((if(d!=null)formatDrawDate(d.date) else if(round==latestRound+1)upcomingDate else "추첨 결과 확인 중")+" 추첨",Modifier.fillMaxWidth(),textAlign=TextAlign.Center,color=Color.Gray,fontSize=14.sp)
  }
  if(loading)CircularProgressIndicator(Modifier.align(Alignment.CenterHorizontally).padding(12.dp))
  if(d!=null){
   Spacer(Modifier.height(10.dp))
   Text("당첨번호",Modifier.fillMaxWidth(),textAlign=TextAlign.Center,fontSize=11.sp,color=Color.Gray)
   Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=Alignment.CenterVertically){d.nums.forEach{Ball(it,LOTTO_BALL_SIZE)};Text("+",fontSize=14.sp,fontWeight=FontWeight.Bold,color=Color.Gray);Column(horizontalAlignment=Alignment.CenterHorizontally){Ball(d.bonus,LOTTO_BALL_SIZE);Text("보너스",fontSize=9.sp,color=Color.Gray)}}
   Card(Modifier.fillMaxWidth().padding(vertical=8.dp)){Column(Modifier.fillMaxWidth().padding(11.dp),horizontalAlignment=Alignment.CenterHorizontally){Text("1등 당첨자 1인당 수령액",fontSize=13.sp,color=Color.Gray);Text(if(d.winners>0)money(d.prize) else "집계 중",fontSize=20.sp,color=Color(0xFFB27A00),fontWeight=FontWeight.Bold)}}
  } else if(round>latestRound) {
   Text("아직 추첨 전인 회차입니다.",Modifier.fillMaxWidth().padding(8.dp),textAlign=TextAlign.Center,color=Color.Gray)
  }
  if(ready&&purchased.isEmpty()&&(d!=null||round>latestRound)){
   Text(if(d!=null)stableWord(noPurchaseWords,round.toLong()*7919L) else "아직 구매한 게임이 없네! 추첨 전에 행운의 번호를 담아보자고!",Modifier.fillMaxWidth().padding(18.dp),textAlign=TextAlign.Center,color=Color(0xFF8B6425),fontSize=15.sp,fontWeight=FontWeight.Bold)
  }else if(purchased.isNotEmpty()){
   Column(Modifier.weight(1f).verticalScroll(rememberScrollState())){
    if(d!=null){
     Card(Modifier.fillMaxWidth().padding(horizontal=4.dp,vertical=8.dp)){Column(Modifier.fillMaxWidth().padding(12.dp),horizontalAlignment=Alignment.CenterHorizontally){
      Text("총 ${purchased.size}게임 구매 · 당첨 ${wins.size}게임",fontSize=13.sp,color=Color.Gray)
      Text(if(bestRank==null)"최고 당첨: 당첨 없음" else "최고 당첨: ${bestRank}등",fontSize=19.sp,fontWeight=FontWeight.Bold,color=if(bestRank==null)Color.Gray else Color(0xFFB27A00))
      Text("총 당첨금: ${money(totalPrize)}",fontSize=21.sp,fontWeight=FontWeight.ExtraBold,color=Color(0xFFB27A00))
      Text(overallResultComment(bestRank,wins.size,purchased.size,round),Modifier.padding(top=5.dp),fontSize=13.sp,fontWeight=FontWeight.Bold,color=Color(0xFF8B6425),textAlign=TextAlign.Center)
     }}
    }
    groups.forEachIndexed{groupIndex,group->
     group.forEachIndexed{index,g->
      val globalIndex=groupIndex*5+index
      Column {
       GameRow(globalIndex+1,g,{buy(g)},{favorite(g)},isFavorite=fav.any{it.nums==g.nums},showPurchaseMarker=false,statusRound=round)
       if(d!=null){
        val result=prizeFor(g,d)
        Column(Modifier.fillMaxWidth().padding(start=68.dp,bottom=5.dp)){
         Text(if(result==null)"당첨되지 않았습니다." else "${result.first}등 당첨 · ${money(result.second)}",fontSize=12.sp,fontWeight=FontWeight.Bold,color=if(result==null)Color.Gray else Color(0xFFB27A00))
         Text(gameResultComment(result,round,g),fontSize=11.sp,color=if(result==null)Color.Gray else Color(0xFF8B6425))
        }
       }
      }
     }
     if(groupIndex<groups.lastIndex)Spacer(Modifier.height(7.dp))
    }
   }
  }
  if(ready&&d==null&&!loading&&round<=latestRound)Text("당첨 결과를 불러오지 못했습니다.",Modifier.padding(18.dp),color=Color.Gray)
 }
}
private object Lotto{
 private const val BASE="https://www.dhlottery.co.kr"
 private fun request(path:String):JSONObject{
  val connection=URL(BASE+path).openConnection() as HttpURLConnection
  try{
   connection.requestMethod="GET"
   connection.connectTimeout=5000
   connection.readTimeout=5000
   connection.setRequestProperty("Accept","application/json")
   connection.setRequestProperty("User-Agent","Mozilla/5.0 (Android) EasyLotto645")
   connection.setRequestProperty("Referer","https://www.dhlottery.co.kr/")
   val code=connection.responseCode
   if(code !in 200..299) throw IllegalStateException("HTTP $code")
   val body=connection.inputStream.bufferedReader(Charsets.UTF_8).use{it.readText()}
   if(!body.trimStart().startsWith("{")) throw IllegalStateException("Non-JSON response")
   return JSONObject(body)
  }finally{connection.disconnect()}
 }
 suspend fun fetch(req:Int?):Draw?=withContext(Dispatchers.IO){
  try{
   val json=if(req==null)request("/lt645/selectPstLt645Info.do")
    else request("/lt645/selectPstLt645InfoNew.do?srchDir=center&srchLtEpsd="+req)
   val list=json.optJSONObject("data")?.optJSONArray("list")?:return@withContext null
   val item=(0 until list.length()).map{list.optJSONObject(it)}.filterNotNull()
    .firstOrNull{req==null||it.optInt("ltEpsd")==req}?:return@withContext null
   val round=item.optInt("ltEpsd")
   val date=item.optString("ltRflYmd")
   val nums=(1..6).map{item.optInt("tm"+it+"WnNo")}
   val bonus=item.optInt("bnsWnNo")
   if(round<=0||parseDrawDate(date)==null||nums.any{it !in 1..45}||nums.distinct().size!=6||bonus !in 1..45||bonus in nums)return@withContext null
   Draw(round,date,nums,bonus,item.optInt("rnk1WnNope"),item.optLong("rnk1WnAmt"),
    item.optLong("rnk2WnAmt"),item.optLong("rnk3WnAmt"),item.optLong("rnk4WnAmt",50000L),item.optLong("rnk5WnAmt",5000L))
  }catch(_:Exception){null}
 }
}
private fun generate():List<Game>{val ratios=listOf(3 to 3,3 to 3,3 to 3,3 to 3,2 to 4,2 to 4,2 to 4,4 to 2,4 to 2,4 to 2).shuffled();val seen=mutableSetOf<String>();return List(10){i->var ns:List<Int>;do{val r=ratios[i];ns=((1..22).shuffled().take(r.first)+(23..45).shuffled().take(r.second)).sorted()}while(!seen.add(ns.joinToString("-")));Game(ns)}}
private fun toggle(old:List<Game>,g:Game,round:Int=0)=if(old.any{it.nums==g.nums})old.filterNot{it.nums==g.nums}else old+Game(g.nums,favoriteRound=round)
private fun readGames(p:android.content.SharedPreferences):List<Game> =try{val a=org.json.JSONArray(p.getString("games","[]"));(0 until a.length()).map{i->val o=a.getJSONObject(i);val oldBought=o.optBoolean("b");Game((1..6).map{o.getInt("n"+it)},o.optInt("r",if(oldBought)p.getInt("round",0) else 0),o.optLong("at",0L))}}catch(_:Exception){emptyList()}
private fun writeGames(p:android.content.SharedPreferences,g:List<Game>){val a=org.json.JSONArray();g.forEach{val o=JSONObject();it.nums.forEachIndexed{i,n->o.put("n"+(i+1),n)};o.put("r",it.purchaseRound);o.put("at",it.purchasedAt);a.put(o)};p.edit().putString("games",a.toString()).apply()}
private fun readFav(p:android.content.SharedPreferences):List<Game> =try{val a=org.json.JSONArray(p.getString("fav","[]"));(0 until a.length()).map{i->val o=a.getJSONObject(i);Game((1..6).map{o.getInt("n"+it)},favoriteRound=o.optInt("fr",0))}}catch(_:Exception){emptyList()}
private fun writeFav(p:android.content.SharedPreferences,g:List<Game>){val a=org.json.JSONArray();g.forEach{val o=JSONObject();it.nums.forEachIndexed{i,n->o.put("n"+(i+1),n)};o.put("fr",it.favoriteRound);a.put(o)};p.edit().putString("fav",a.toString()).apply()}
private fun markGamePurchased(old:List<Game>,g:Game,round:Int):List<Game>{val r=round.coerceAtLeast(1);if(old.any{it.nums==g.nums&&it.purchaseRound==r})return old;return old+Game(g.nums,r,System.currentTimeMillis())}
private fun buyGame(old:List<Game>,g:Game,round:Int):List<Game>{val r=round.coerceAtLeast(1);if(old.any{it.nums==g.nums&&it.purchaseRound==r})return old.filterNot{it.nums==g.nums&&it.purchaseRound==r};return old+Game(g.nums,r,System.currentTimeMillis())}

private fun parseDrawDate(raw:String)=try{val digits=raw.filter{it.isDigit()};if(digits.length<8)null else SimpleDateFormat("yyyyMMdd",Locale.KOREA).parse(digits.take(8))}catch(_:Exception){null}
private fun formatDrawDate(raw:String):String=parseDrawDate(raw)?.let{SimpleDateFormat("yyyy년 MM월 dd일",Locale.KOREA).format(it)}?:raw
private fun nextDrawDate(raw:String?):String { return try { val parsed=raw?.let{parseDrawDate(it)}; if(parsed==null) "추첨일 확인 중" else { val c=Calendar.getInstance(); c.time=parsed; c.add(Calendar.DAY_OF_YEAR,7); SimpleDateFormat("yyyy년 MM월 dd일",Locale.KOREA).format(c.time) } } catch(_:Exception) { "추첨일 확인 중" } }


private fun isPurchaseTagActive(latestDrawDate:String):Boolean {
 val latestDate=parseDrawDate(latestDrawDate)?:return false
 val target=Calendar.getInstance(java.util.TimeZone.getTimeZone("Asia/Seoul"),Locale.KOREA)
 target.time=latestDate
 target.add(Calendar.DAY_OF_YEAR,7)
 target.set(Calendar.HOUR_OF_DAY,23);target.set(Calendar.MINUTE,59);target.set(Calendar.SECOND,59);target.set(Calendar.MILLISECOND,999)
 val now=Calendar.getInstance(java.util.TimeZone.getTimeZone("Asia/Seoul"),Locale.KOREA)
 return !now.after(target)
}

private fun isSalesOpen():Boolean {
 val cal=Calendar.getInstance(java.util.TimeZone.getTimeZone("Asia/Seoul"),Locale.KOREA)
 val day=cal.get(Calendar.DAY_OF_WEEK);val hour=cal.get(Calendar.HOUR_OF_DAY);val minute=cal.get(Calendar.MINUTE)
 val minutes=hour*60+minute
 return when(day){
  Calendar.SATURDAY -> minutes < 20*60 && minutes >= 6*60
  Calendar.SUNDAY -> minutes >= 6*60
  else -> minutes >= 6*60
 }
}
