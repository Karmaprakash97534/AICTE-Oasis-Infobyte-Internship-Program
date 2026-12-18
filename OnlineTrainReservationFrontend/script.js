const sampleTrains = [
  {number:"12001",name:"Bhopal Shatabdi Express",depart:"05:55",arrive:"14:00",duration:"8h 05m",classes:["AC 1 Tier","AC 2 Tier","AC 3 Tier","Chair Car"],fare:850},
  {number:"12951",name:"Mumbai Rajdhani Express",depart:"16:35",arrive:"08:35",duration:"16h 00m",classes:["AC 1 Tier","AC 2 Tier","AC 3 Tier"],fare:1450},
  {number:"12627",name:"Karnataka Express",depart:"19:20",arrive:"10:30",duration:"15h 10m",classes:["AC 2 Tier","AC 3 Tier","Sleeper"],fare:720},
  {number:"12723",name:"Telangana Express",depart:"06:25",arrive:"07:10",duration:"24h 45m",classes:["AC 2 Tier","AC 3 Tier","Sleeper"],fare:680},
  {number:"12137",name:"Punjab Mail",depart:"19:40",arrive:"05:15",duration:"9h 35m",classes:["AC 2 Tier","AC 3 Tier","Sleeper"],fare:590}
];
let chosenTrain = null;
const $ = id => document.getElementById(id);
const getBookings = () => JSON.parse(localStorage.getItem("railbook_bookings") || "[]");
const saveBookings = data => localStorage.setItem("railbook_bookings", JSON.stringify(data));
const safe = value => String(value).replace(/[&<>"']/g, c => ({"&":"&amp;","<":"&lt;",">":"&gt;",'"':"&quot;","'":"&#39;"}[c]));
const today = new Date(); $("journeyDate").value = new Date(today.getTime()-today.getTimezoneOffset()*60000).toISOString().slice(0,10);
$("journeyDate").min = $("journeyDate").value;
$("swapBtn").addEventListener("click",()=>{const a=$("from").value;$("from").value=$("to").value;$("to").value=a;});
$("searchForm").addEventListener("submit",e=>{
  e.preventDefault();
  const from=$("from").value.trim(),to=$("to").value.trim(),date=$("journeyDate").value,cls=$("travelClass").value;
  if(from.toLowerCase()===to.toLowerCase()){alert("From and To stations must be different.");return;}
  $("routeLabel").textContent=`${from} → ${to} · ${new Date(date+"T00:00:00").toLocaleDateString("en-IN",{day:"numeric",month:"short",year:"numeric"})}`;
  const matches=sampleTrains.filter(t=>cls==="Any Class"||t.classes.includes(cls));
  $("trainResults").innerHTML=matches.map(t=>`<article class="train-card">
    <div><h3>${t.name}</h3><p>${t.number} · Runs daily (sample data)</p></div>
    <div class="train-time">${t.depart}<small>${safe(from)}</small></div>
    <div class="train-time">${t.arrive}<small>${safe(to)} · ${t.duration}</small></div>
    <button class="primary-btn book-train" data-train="${t.number}">Book · ₹${t.fare}*</button>
  </article>`).join("") || "<p>No sample trains match this class.</p>";
  $("resultsSection").classList.remove("hidden");
  $("resultsSection").scrollIntoView({behavior:"smooth",block:"start"});
  document.querySelectorAll(".book-train").forEach(btn=>btn.addEventListener("click",()=>openBooking(sampleTrains.find(t=>t.number===btn.dataset.train))));
});
function openBooking(train){
  chosenTrain=train;
  $("selectedTrain").innerHTML=`<strong>${safe(train.name)} (${train.number})</strong><br>${safe($("from").value)} → ${safe($("to").value)} · ${safe($("journeyDate").value)}<br>Class: ${safe($("travelClass").value==="Any Class"?train.classes[0]:$("travelClass").value)} · Indicative demo fare: ₹${train.fare}`;
  $("bookingModal").classList.remove("hidden");
}
$("bookingForm").addEventListener("submit",e=>{
  e.preventDefault();
  if(!chosenTrain)return;
  const booking={pnr:"RB"+Date.now().toString().slice(-12),name:$("passengerName").value.trim(),age:$("passengerAge").value,gender:$("passengerGender").value,phone:$("passengerPhone").value,trainNumber:chosenTrain.number,trainName:chosenTrain.name,from:$("from").value.trim(),to:$("to").value.trim(),date:$("journeyDate").value,travelClass:$("travelClass").value==="Any Class"?chosenTrain.classes[0]:$("travelClass").value,status:"CONFIRMED",createdAt:new Date().toLocaleString("en-IN")};
  const bookings=getBookings();bookings.unshift(booking);saveBookings(bookings);
  $("bookingModal").classList.add("hidden");
  $("confirmedPnr").textContent=booking.pnr;
  $("confirmedDetails").innerHTML=`<strong>${safe(booking.name)}</strong><br>${safe(booking.trainName)} (${booking.trainNumber})<br>${safe(booking.from)} → ${safe(booking.to)}<br>${safe(booking.date)} · ${safe(booking.travelClass)}<br>Status: ${booking.status}`;
  $("confirmationModal").classList.remove("hidden");$("bookingForm").reset();
});
document.querySelectorAll("[data-close]").forEach(b=>b.addEventListener("click",()=>$(b.dataset.close).classList.add("hidden")));
$("doneBtn").addEventListener("click",()=>{$("confirmationModal").classList.add("hidden");});
$("pnrForm").addEventListener("submit",e=>{
  e.preventDefault();const pnr=$("pnrInput").value.trim().toUpperCase();const b=getBookings().find(x=>x.pnr.toUpperCase()===pnr);
  $("pnrResult").classList.remove("hidden");
  $("pnrResult").innerHTML=b?`<strong>${safe(b.status)}</strong><br>Passenger: ${safe(b.name)}<br>Train: ${safe(b.trainName)} (${safe(b.trainNumber)})<br>Route: ${safe(b.from)} → ${safe(b.to)}<br>Journey: ${safe(b.date)}<br>PNR: ${safe(b.pnr)}`:"No booking found for this PNR in this browser.";
});
$("viewBookings").addEventListener("click",()=>{renderBookings();$("bookingsSection").classList.remove("hidden");$("bookingsSection").scrollIntoView({behavior:"smooth"});});
function renderBookings(){
  const bookings=getBookings();
  $("bookingList").innerHTML=bookings.length?bookings.map(b=>`<article class="booking-row">
    <div><strong>${safe(b.name)} · ${safe(b.pnr)}</strong><p>${safe(b.trainName)} (${safe(b.trainNumber)}) · ${safe(b.from)} → ${safe(b.to)} · ${safe(b.date)}</p><p>Class: ${safe(b.travelClass)} · Status: ${safe(b.status)}</p></div>
    ${b.status==="CONFIRMED"?`<button class="cancel-btn" data-cancel="${safe(b.pnr)}">Cancel booking</button>`:"<span class='route-label'>Cancelled</span>"}
  </article>`).join(""):"<p class='muted'>No demo bookings saved in this browser yet.</p>";
  document.querySelectorAll("[data-cancel]").forEach(btn=>btn.addEventListener("click",()=>{
    if(!confirm("Cancel this demo reservation?"))return;
    const updated=getBookings().map(b=>b.pnr===btn.dataset.cancel?{...b,status:"CANCELLED"}:b);saveBookings(updated);renderBookings();
  }));
}
$("loginBtn").addEventListener("click",()=>alert("Demo frontend: user login is not connected yet."));
