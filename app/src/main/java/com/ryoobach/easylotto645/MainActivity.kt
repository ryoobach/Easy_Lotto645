package com.ryoobach.easylotto645
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.delay
import org.json.JSONObject
import java.net.URL

private val cream=Color(0xFFFFF8E8); private val ink=Color(0xFF30291F)
private val greetings=listOf("자~ 행운아, 나와라!","오늘은 대박 나는 날!","복덩이 번호 출동!","1등아, 기다려라!","두근두근, 행운 발사!","오늘의 행운은 내 것!")
private val spells=listOf("뿅!","뿅뿅!","얍얍!","뾰로롱~","뚝딱!","뿌슝!","뿌잉뿌잉","짠짠!","슝슝!","호잇!")
private val resultWords=listOf("대박!","잭팟!","두근두근","행운왔니?","당첨됐나?","심봤다!","까꿍!","와르르!","터졌다!","대박확인!")
private data class Game(val nums:List<Int>,val bought:Boolean=false)
private data class Draw(val round:Int,val date:String,val nums:List<Int>,val bonus:Int,val winners:Int,val prize:Long)
private enum class Page{HOME,MAKE,BUY,CHECK,FAV}
class MainActivity:ComponentActivity(){override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState);setContent{App()}}}

@Composable private fun App(){
 val ctx=androidx.compose.ui.platform.LocalContext.current; val pref=remember{ctx.getSharedPreferences("lotto645",0)}
 var page by remember{mutableStateOf(Page.HOME)}; var games by remember{mutableStateOf(readGames(pref))}; var fav by remember{mutableStateOf(readFav(pref))}
 var round by remember{mutableIntStateOf(pref.getInt("round",0))}; var draw by remember{mutableStateOf<Draw?>(null)}; var loading by remember{mutableStateOf(false)}
 var showSplash by remember{mutableStateOf(true)}; var splashStage by remember{mutableIntStateOf(0)}
 var greeting by remember{mutableStateOf(greetings.random())}; var spell by remember{mutableStateOf(spells.random())}; var resultWord by remember{mutableStateOf(resultWords.random())}
 LaunchedEffect(Unit){delay(650);splashStage=1;delay(750);splashStage=2;delay(950);showSplash=false}
 LaunchedEffect(page,round){if(page==Page.CHECK){loading=true;val d=withContext(Dispatchers.IO){Lotto.fetch(if(round==0)null else round)};if(d!=null){draw=d;if(round==0){round=d.round;pref.edit().putInt("round",round).apply()}};loading=false}}
 MaterialTheme(colorScheme=lightColorScheme(primary=Color(0xFFE6A800),background=cream,surface=Color.White)){
 Surface(Modifier.fillMaxSize(),color=cream){Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().padding(horizontal=17.dp)){
 if(showSplash) SplashScreen(splashStage) else when(page){
 Page.HOME->Home(greeting){page=it}
 Page.MAKE->MakePage(games,spell,{page=Page.HOME},{games=generate();spell=spells.random();writeGames(pref,games)},{g->fav=toggle(fav,g);writeFav(pref,fav)})
 Page.BUY->BuyPage(games,{page=Page.HOME},{g->games=games.map{if(it.nums==g.nums)it.copy(bought=!it.bought)else it};writeGames(pref,games)},{g->fav=toggle(fav,g);writeFav(pref,fav)})
 Page.FAV->FavPage(fav,{page=Page.HOME},{g->fav=fav.filterNot{it.nums==g.nums};writeFav(pref,fav)})
 Page.CHECK->ResultPage(draw,round,loading,resultWord,{page=Page.HOME},{d->round=(round+d).coerceAtLeast(1);pref.edit().putInt("round",round).apply();resultWord=resultWords.random()})
 }
 }}
}

}

@Composable private fun SplashScreen(stage:Int){
 Column(Modifier.fillMaxSize().background(cream).padding(22.dp),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.Center){
  Brand(116);Spacer(Modifier.height(22.dp));Text("Easy Lotto645",fontSize=30.sp,fontWeight=FontWeight.Black,color=ink);Spacer(Modifier.height(30.dp))
  Text("1 / 8,145,060",fontSize=27.sp,fontWeight=FontWeight.ExtraBold,color=Color(0xFF9B6A13))
  Text("━━━━━━━━━━━━━━→",fontSize=25.sp,fontWeight=FontWeight.Bold,color=Color(0xFFE0A000))
  Text("1 / 5",fontSize=if(stage>=1)34.sp else 25.sp,fontWeight=FontWeight.Black,color=if(stage>=1)Color(0xFFE29A00) else Color.LightGray)
  Text("↓",fontSize=27.sp,color=Color(0xFFE0A000))
  Text("1 / 1",fontSize=if(stage>=2)52.sp else 28.sp,fontWeight=FontWeight.Black,color=if(stage>=2)Color(0xFFE04B37) else Color.LightGray)
  if(stage>=2){Spacer(Modifier.height(10.dp));Text("오늘은 내가 1등!",fontSize=22.sp,fontWeight=FontWeight.ExtraBold,color=Color(0xFFD18A00))}
 }
}
@Composable private fun Brand(size:Int){Box(Modifier.size(size.dp).clip(CircleShape).background(Color(0xFFFFC52E)).border(2.dp,Color(0xFFE3A000),CircleShape),contentAlignment=Alignment.Center){Text("L",fontSize=(size*.55f).sp,fontWeight=FontWeight.Black,color=Color.White)}}
@Composable private fun Home(greeting:String,open:(Page)->Unit){
 Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(15.dp)){
 Spacer(Modifier.height(24.dp));Row(verticalAlignment=Alignment.CenterVertically){Brand(76);Spacer(Modifier.width(13.dp));Text("Easy Lotto645",fontSize=29.sp,fontWeight=FontWeight.Black,color=ink)}
 Text(greeting,fontSize=21.sp,fontWeight=FontWeight.Bold,color=Color(0xFF78531A),textAlign=TextAlign.Center)
 val items=listOf(Triple("뿅뿅!","행운번호 10게임 만들기",Page.MAKE),Triple("구매","구매한 번호 관리",Page.BUY),Triple("두근두근","당첨 확인 · 과거 회차",Page.CHECK),Triple("즐겨찾기","내가 찜한 번호",Page.FAV))
 items.chunked(2).forEach{row->Row(horizontalArrangement=Arrangement.spacedBy(11.dp)){row.forEach{item->Card(Modifier.weight(1f).height(157.dp).clickable{open(item.third)},shape=RoundedCornerShape(21.dp),colors=CardDefaults.cardColors(containerColor=tile(item.third))){Column(Modifier.fillMaxSize().padding(11.dp),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.Center){Row(verticalAlignment=Alignment.CenterVertically){Brand(22);Spacer(Modifier.width(5.dp));Text("Easy Lotto645",fontSize=11.sp,fontWeight=FontWeight.Bold,color=ink)};Spacer(Modifier.height(12.dp));Text(item.first,fontSize=23.sp,fontWeight=FontWeight.ExtraBold,color=ink);Text(item.second,fontSize=11.sp,color=ink,textAlign=TextAlign.Center)}}}}}
 Spacer(Modifier.height(7.dp));Text("Ryoo Jaesang & 최피디",fontSize=12.sp,color=Color(0xFF927D58))
 }}
private fun tile(p:Page)=when(p){Page.MAKE->Color(0xFFFFE19A);Page.BUY->Color(0xFFDCEAFF);Page.CHECK->Color(0xFFFFE0DF);Page.FAV->Color(0xFFDDF1D8);else->Color.White}
@Composable private fun Header(t:String,back:()->Unit){Row(Modifier.fillMaxWidth().padding(vertical=12.dp),verticalAlignment=Alignment.CenterVertically){IconButton(onClick=back){Icon(Icons.Default.ArrowBack,"뒤로")};Text(t,fontSize=22.sp,fontWeight=FontWeight.Bold,color=ink)}}
@Composable private fun MakePage(gs:List<Game>,spell:String,back:()->Unit,make:()->Unit,favorite:(Game)->Unit){Column(Modifier.fillMaxSize()){Header("뿅뿅!",back);Button(onClick=make,Modifier.fillMaxWidth().height(42.dp),contentPadding=PaddingValues(4.dp)){Text(spell+"  새 번호 10게임 만들기",fontSize=16.sp)};Spacer(Modifier.height(4.dp));Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(2.dp)){gs.take(10).forEachIndexed{i,g->GameRow(i+1,g,{favorite(g)},compact=true)}}}}
@Composable private fun BuyPage(gs:List<Game>,back:()->Unit,toggle:(Game)->Unit,favorite:(Game)->Unit){Column(Modifier.fillMaxSize()){Header("구매",back);Text("판매점에서 번호를 입력한 뒤 구매 완료를 표시하세요.",fontSize=13.sp);Column(Modifier.weight(1f).verticalScroll(rememberScrollState())){gs.forEachIndexed{i,g->GameRow(i+1,g){favorite(g)};TextButton(onClick={toggle(g)},modifier=Modifier.align(Alignment.End)){Text(if(g.bought)"구매 완료 ✓ (취소)" else "구매 완료로 표시")}}}}}
@Composable private fun FavPage(gs:List<Game>,back:()->Unit,remove:(Game)->Unit){Column(Modifier.fillMaxSize()){Header("즐겨찾기",back);if(gs.isEmpty())Text("아직 찜한 번호가 없습니다.",Modifier.fillMaxWidth().padding(25.dp),textAlign=TextAlign.Center);Column(Modifier.weight(1f).verticalScroll(rememberScrollState())){gs.forEachIndexed{i,g->Row(verticalAlignment=Alignment.CenterVertically){Box(Modifier.weight(1f)){GameRow(i+1,g){remove(g)}};TextButton(onClick={remove(g)}){Text("삭제")}}}}}}
@Composable private fun GameRow(i:Int,g:Game,fav:()->Unit,compact:Boolean=false){Card(Modifier.fillMaxWidth().then(if(compact)Modifier else Modifier.padding(vertical=3.dp)),shape=RoundedCornerShape(if(compact)10.dp else 15.dp)){Row(Modifier.fillMaxWidth().padding(if(compact)5.dp else 11.dp),verticalAlignment=Alignment.CenterVertically){Text("%02d".format(i),fontSize=if(compact)12.sp else 14.sp,fontWeight=FontWeight.Bold,color=Color(0xFF80622B));if(g.bought)Text(" 구매완료",fontSize=9.sp,color=Color(0xFF2D7B3D));Spacer(Modifier.weight(1f));Row(Modifier.weight(5f),horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=Alignment.CenterVertically){g.nums.forEach{Ball(it,if(compact)29 else 41)}};IconButton(onClick=fav,modifier=Modifier.size(if(compact)25.dp else 30.dp)){Icon(Icons.Default.FavoriteBorder,"즐겨찾기",modifier=Modifier.size(if(compact)17.dp else 22.dp),tint=Color(0xFFE45C60))}}}}
@Composable private fun Ball(n:Int,size:Int=41){val c=when(n){in 1..10->Color(0xFFFBC52D);in 11..20->Color(0xFF4C9BE8);in 21..30->Color(0xFFE85B55);in 31..40->Color(0xFF9DA2A8);else->Color(0xFF65B879)};Box(Modifier.size(size.dp).clip(CircleShape).background(c),contentAlignment=Alignment.Center){Text(n.toString(),fontSize=(size*.36f).sp,fontWeight=FontWeight.Bold,color=Color.White)}}
@Composable private fun ResultPage(d:Draw?,round:Int,loading:Boolean,word:String,back:()->Unit,move:(Int)->Unit){Column(Modifier.fillMaxSize()){Header(word,back);Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.Center,verticalAlignment=Alignment.CenterVertically){IconButton(onClick={move(-1)},enabled=round>1){Icon(Icons.Default.KeyboardArrowUp,"이전 회차",Modifier.size(34.dp))};Text(if(d!=null)"제"+d.round+"회 당첨 결과" else "제"+round+"회 당첨 결과",fontSize=21.sp,fontWeight=FontWeight.Bold,color=ink);IconButton(onClick={move(1)},enabled=round>0){Icon(Icons.Default.KeyboardArrowDown,"다음 회차",Modifier.size(34.dp))}}
 if(loading)CircularProgressIndicator(Modifier.align(Alignment.CenterHorizontally).padding(15.dp))
 if(d!=null){Text(d.date,Modifier.fillMaxWidth(),textAlign=TextAlign.Center,color=Color.Gray);Spacer(Modifier.height(18.dp));Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween){d.nums.forEach{Ball(it)}};Spacer(Modifier.height(10.dp));Text("보너스",Modifier.fillMaxWidth(),textAlign=TextAlign.Center,color=Color.Gray);Ball(d.bonus);Spacer(Modifier.height(20.dp));Card{Column(Modifier.padding(17.dp)){Text("1등 당첨자 "+d.winners+"명",fontSize=18.sp,fontWeight=FontWeight.Bold);Text(if(d.winners>0)"1인당 "+ "%,d".format(d.prize)+"원" else "당첨금 집계 중",fontSize=19.sp,color=Color(0xFFB27A00),fontWeight=FontWeight.Bold)}}}else if(!loading)Text("당첨 결과를 불러오지 못했습니다.",Modifier.padding(18.dp),color=Color.Gray)
}}
private object Lotto{
 suspend fun fetch(req:Int?):Draw?=withContext(Dispatchers.IO){try{val n=req?:latest();val j=JSONObject(URL("https://www.dhlottery.co.kr/common.do?method=getLottoNumber&drwNo="+n).readText());if(j.optString("returnValue")!="success")return@withContext null;Draw(j.getInt("drwNo"),j.getString("drwNoDate"),(1..6).map{j.getInt("drwtNo"+it)},j.getInt("bnusNo"),j.getInt("firstPrzwnerCo"),j.getLong("firstWinamnt"))}catch(_:Exception){null}}
 private fun latest():Int{var lo=1;var hi=2000;while(lo<hi){val mid=(lo+hi+1)/2;val ok=try{JSONObject(URL("https://www.dhlottery.co.kr/common.do?method=getLottoNumber&drwNo="+mid).readText()).optString("returnValue")=="success"}catch(_:Exception){false};if(ok)lo=mid else hi=mid-1};return lo}
}
private fun generate():List<Game>{val ratios=listOf(3 to 3,3 to 3,3 to 3,3 to 3,2 to 4,2 to 4,2 to 4,4 to 2,4 to 2,4 to 2).shuffled();val seen=mutableSetOf<String>();return List(10){i->var ns:List<Int>;do{val r=ratios[i];ns=((1..22).shuffled().take(r.first)+(23..45).shuffled().take(r.second)).sorted()}while(!seen.add(ns.joinToString("-")));Game(ns)}}
private fun toggle(old:List<Game>,g:Game)=if(old.any{it.nums==g.nums})old.filterNot{it.nums==g.nums}else old+g
private fun readGames(p:android.content.SharedPreferences):List<Game> =try{val a=org.json.JSONArray(p.getString("games","[]"));(0 until a.length()).map{i->val o=a.getJSONObject(i);Game((1..6).map{o.getInt("n"+it)},o.optBoolean("b"))}}catch(_:Exception){emptyList()}
private fun writeGames(p:android.content.SharedPreferences,g:List<Game>){val a=org.json.JSONArray();g.forEach{val o=JSONObject();it.nums.forEachIndexed{i,n->o.put("n"+(i+1),n)};o.put("b",it.bought);a.put(o)};p.edit().putString("games",a.toString()).apply()}
private fun readFav(p:android.content.SharedPreferences):List<Game> =try{val a=org.json.JSONArray(p.getString("fav","[]"));(0 until a.length()).map{i->val o=a.getJSONObject(i);Game((1..6).map{o.getInt("n"+it)})}}catch(_:Exception){emptyList()}
private fun writeFav(p:android.content.SharedPreferences,g:List<Game>){val a=org.json.JSONArray();g.forEach{val o=JSONObject();it.nums.forEachIndexed{i,n->o.put("n"+(i+1),n)};a.put(o)};p.edit().putString("fav",a.toString()).apply()}
