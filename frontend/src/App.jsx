import { useEffect, useMemo, useState } from "react";
import {
  CalendarDays, MapPin, Ticket, Search, UserRound, LogOut, Plus,
  SlidersHorizontal, Clock3, Armchair, Sparkles, LayoutDashboard,
  ClipboardList, X, LoaderCircle, ChevronRight, ShieldCheck, RefreshCw
} from "lucide-react";
import { api, money, dateTime } from "./api";

const emptyFilters = { name: "", venue: "", category: "", startDate: "", endDate: "", minPrice: "", maxPrice: "" };
const blankEvent = { name: "", venue: "", category: "", eventDateTime: "", ticketPrice: "", availableSeats: "" };

function App() {
  const [token, setToken] = useState(() => localStorage.getItem("evently_token") || "");
  const [email, setEmail] = useState(() => localStorage.getItem("evently_email") || "");
  const [authMode, setAuthMode] = useState("login");
  const [authForm, setAuthForm] = useState({ name: "", email: "", password: "" });
  const [events, setEvents] = useState([]);
  const [adminEvents, setAdminEvents] = useState([]);
  const [bookings, setBookings] = useState([]);
  const [filters, setFilters] = useState(emptyFilters);
  const [activeTab, setActiveTab] = useState("discover");
  const [loading, setLoading] = useState(false);
  const [authLoading, setAuthLoading] = useState(false);
  const [error, setError] = useState("");
  const [notice, setNotice] = useState("");
  const [ticketCounts, setTicketCounts] = useState({});
  const [eventForm, setEventForm] = useState(blankEvent);
  const [editingId, setEditingId] = useState(null);
  const [seatInputs, setSeatInputs] = useState({});
  const [showEventForm, setShowEventForm] = useState(false);

  const signedIn = Boolean(token);

  useEffect(() => {
    if (token) {
      loadEvents(filters, token);
      loadBookings(token);
    }
  }, []);

  useEffect(() => {
    if (!error && !notice) return undefined;
    const timeoutId = window.setTimeout(() => {
      setError("");
      setNotice("");
    }, 5000);
    return () => window.clearTimeout(timeoutId);
  }, [error, notice]);

  async function loadEvents(searchFilters = filters, authToken = token) {
    if (!authToken) {
      setEvents([]);
      return;
    }
    setLoading(true); setError("");
    try {
      const hasFilters = Object.values(searchFilters).some(v => String(v).trim() !== "");
      const params = new URLSearchParams();
      Object.entries(searchFilters).forEach(([key, value]) => {
        if (value !== "") {
          let v = value;
          if (key === "startDate" || key === "endDate") v = `${value}:00`;
          params.set(key, v);
        }
      });
      const path = hasFilters ? `/api/events/search?${params.toString()}` : "/api/events";
      const result = await api(path, { token: authToken });
      setEvents(Array.isArray(result) ? result : []);
    } catch (e) { setError(e.message); }
    finally { setLoading(false); }
  }

  // Admin workspace always loads the complete, unfiltered event list.
  async function loadAdminEvents(authToken = token) {
    if (!authToken) {
      setAdminEvents([]);
      return;
    }
    try {
      const result = await api("/api/events", { token: authToken });
      setAdminEvents(Array.isArray(result) ? result : []);
    } catch (e) {
      setError(e.message);
    }
  }

  async function loadBookings(currentToken = token) {
    if (!currentToken) return;
    try {
      const result = await api("/api/bookings/me", { token: currentToken });
      setBookings(Array.isArray(result) ? result : []);
    } catch (e) { setError(e.message); }
  }

  async function handleAuth(e) {
    e.preventDefault(); setAuthLoading(true); setError(""); setNotice("");
    try {
      if (authMode === "register") {
        await api("/api/auth/register", { method: "POST", body: authForm });
      }
      const result = await api("/api/auth/login", {
        method: "POST",
        body: { email: authForm.email, password: authForm.password }
      });
      const newToken = result.token;
      if (!newToken) throw new Error("The login response did not contain a token.");
      localStorage.setItem("evently_token", newToken);
      localStorage.setItem("evently_email", authForm.email);
     setToken(newToken);
setEmail(authForm.email);
setActiveTab("discover");
setNotice(authMode === "register" ? "Account created. You are now signed in." : "Welcome back!");
      await loadAdminEvents(newToken);
    } catch (e) { setError(e.message); }
    finally { setAuthLoading(false); }
  }

  function signOut() {
    localStorage.removeItem("evently_token");
    localStorage.removeItem("evently_email");
    setToken(""); setEmail(""); setBookings([]);
    setNotice("You have signed out.");
    setActiveTab("discover");
  }

  async function book(eventId) {
    if (!signedIn) { setError("Please sign in before booking tickets."); return; }
    const tickets = Number(ticketCounts[eventId] || 1);
    if (!Number.isInteger(tickets) || tickets < 1) { setError("Enter at least one ticket."); return; }
    setError(""); setNotice("");
    try {
      await api(`/api/events/${eventId}/book`, { token, method: "POST", body: { tickets } });
      setNotice("Your booking was successful!");
      await loadEvents(); await loadBookings();
    } catch (e) { setError(e.message); }
  }

  async function cancelBooking(id) {
    setError(""); setNotice("");
    try {
      await api(`/api/bookings/${id}/cancel`, { token, method: "POST" });
      setNotice("Booking cancelled and seats returned.");
      await loadBookings(); await loadEvents();
    } catch (e) { setError(e.message); }
  }

  async function saveEvent(e) {
    e.preventDefault(); setError(""); setNotice("");
    const payload = {
      ...eventForm,
      eventDateTime: eventForm.eventDateTime ? `${eventForm.eventDateTime}:00` : "",
      ticketPrice: Number(eventForm.ticketPrice),
      availableSeats: Number(eventForm.availableSeats)
    };
    try {
      await api(editingId ? `/api/events/${editingId}` : "/api/events", {
        token, method: editingId ? "PUT" : "POST", body: payload
      });
      setNotice(editingId ? "Event updated." : "Event created.");
      setEventForm(blankEvent); setEditingId(null); setShowEventForm(false);
      await Promise.all([loadEvents(), loadAdminEvents()]);
    } catch (e) { setError(e.message); }
  }

  function startEdit(event) {
    setEditingId(event.id);
    setEventForm({
      name: event.name || "", venue: event.venue || "", category: event.category || "",
      eventDateTime: event.eventDateTime ? event.eventDateTime.slice(0, 16) : "",
      ticketPrice: event.ticketPrice ?? "", availableSeats: event.availableSeats ?? ""
    });
    setShowEventForm(true); setActiveTab("admin");
  }

  async function deleteEvent(id) {
    if (!window.confirm("Delete this event? This cannot be undone.")) return;
    try {
      await api(`/api/events/${id}`, { token, method: "DELETE" });
      setNotice("Event deleted."); await Promise.all([loadEvents(), loadAdminEvents()]);
    } catch (e) { setError(e.message); }
  }

  async function addSeats(id) {
    const seats = Number(seatInputs[id]);
    if (!Number.isInteger(seats) || seats < 1) { setError("Enter a positive whole number of seats."); return; }
    try {
      await api(`/api/events/${id}/add-seats`, { token, method: "POST", body: { seats } });
      setNotice("Seats added successfully."); setSeatInputs(s => ({ ...s, [id]: "" })); await Promise.all([loadEvents(), loadAdminEvents()]);
    } catch (e) { setError(e.message); }
  }

  const upcomingEvents = useMemo(() => events.filter(ev => !ev.eventDateTime || new Date(ev.eventDateTime) >= new Date()), [events]);
 
const categories = [
  ...new Map(
    [...events, ...adminEvents]
      .filter(e => e.category?.trim())
      .map(e => [
        e.category.trim().toLowerCase(),
        e.category.trim()
      ])
  ).values()
];

  return (
    <div className="min-h-screen bg-canvas text-ink">
      <header className="sticky top-0 z-30 border-b border-slate-200/80 bg-white/90 backdrop-blur-xl">
        <div className="mx-auto flex max-w-7xl items-center justify-between px-5 py-4 lg:px-8">
          <button className="flex items-center gap-3" onClick={() => setActiveTab("discover")}>
            <span className="grid h-10 w-10 place-items-center rounded-2xl bg-brand text-white shadow-lg shadow-violet-200"><Ticket size={21}/></span>
            <span className="text-left"><span className="block text-lg font-black tracking-tight">evently<span className="text-brand">.</span></span><span className="block text-[10px] font-semibold uppercase tracking-[.2em] text-slate-400">Find your next moment</span></span>
          </button>
          <nav className="hidden items-center gap-1 md:flex">
            <NavButton active={activeTab === "discover"} onClick={() => setActiveTab("discover")} icon={<Sparkles size={16}/>}>Discover</NavButton>
            {signedIn && <NavButton active={activeTab === "bookings"} onClick={() => {setActiveTab("bookings"); loadBookings();}} icon={<ClipboardList size={16}/>}>My bookings</NavButton>}
            {signedIn && <NavButton active={activeTab === "admin"} onClick={() => {setActiveTab("admin"); loadAdminEvents();}} icon={<LayoutDashboard size={16}/>}>Admin tools</NavButton>}
          </nav>
          <div className="flex items-center gap-2">
            {signedIn ? <>
              <span className="hidden max-w-40 truncate text-xs font-semibold text-slate-500 sm:block">{email}</span>
              <button onClick={signOut} className="btn-ghost"><LogOut size={16}/> <span className="hidden sm:inline">Sign out</span></button>
            </> : <button onClick={() => {setActiveTab("auth");setAuthMode("login");}} className="btn-primary"><UserRound size={16}/> Sign in</button>}
          </div>
        </div>
      </header>

      <main className="mx-auto max-w-7xl px-5 pb-20 pt-8 lg:px-8">
        {(error || notice) && (
  <div
    role="alert"
    className={`animate-toast fixed right-5 top-24 z-50 flex w-[calc(100%-2.5rem)] max-w-md items-center justify-between gap-4 rounded-2xl border px-5 py-4 text-sm font-semibold shadow-2xl backdrop-blur-xl ${
      error
        ? "border-rose-200 bg-rose-50/95 text-rose-700"
        : "border-emerald-200 bg-emerald-50/95 text-emerald-700"
    }`}
  >
    <span className="flex items-center gap-2">
      {error ? <X size={18}/> : <ShieldCheck size={20}/>}
      {error || notice}
    </span>
    <button
      onClick={() => { setError(""); setNotice(""); }}
      className="rounded-full p-1 hover:bg-black/5"
    >
      <X size={17}/>
    </button>
  </div>
)}

        {activeTab === "auth" && <AuthPanel mode={authMode} setMode={setAuthMode} form={authForm} setForm={setAuthForm} onSubmit={handleAuth} loading={authLoading}/>}

        {activeTab === "discover" && <>
          <section className="animate-hero relative overflow-hidden rounded-[2rem] bg-ink px-7 py-10 text-white shadow-soft sm:px-12 sm:py-14">
            <div className="absolute -right-16 -top-28 h-80 w-80 rounded-full bg-brand/30 blur-3xl"/>
            <div className="absolute bottom-[-7rem] right-1/3 h-64 w-64 rounded-full bg-cyan-400/15 blur-3xl"/>
            <div className="relative max-w-2xl">
              <div className="mb-5 inline-flex items-center gap-2 rounded-full border border-white/15 bg-white/10 px-3 py-1.5 text-xs font-semibold text-violet-100"><Sparkles size={14}/> Make plans worth remembering</div>
              <h1 className="text-4xl font-black leading-[1.08] tracking-tight sm:text-6xl">Good times are<br/><span className="text-violet-300">just one ticket</span> away.</h1>
              <p className="mt-5 max-w-lg text-sm leading-6 text-slate-300 sm:text-base">Explore concerts, conferences and experiences around you. Find your event and save your seat.</p>
              <button onClick={() => document.getElementById("event-list")?.scrollIntoView({behavior:"smooth"})} className="mt-7 inline-flex items-center gap-2 rounded-xl bg-white px-5 py-3 text-sm font-bold text-ink transition hover:-translate-y-0.5">Explore events <ChevronRight size={17}/></button>
            </div>
            <div className="absolute bottom-8 right-10 hidden w-64 rotate-3 rounded-3xl border border-white/15 bg-white/10 p-5 backdrop-blur md:block">
              <div className="mb-8 flex items-center justify-between"><span className="text-xs font-semibold text-violet-100">YOUR NEXT PLAN</span><Ticket size={19}/></div>
              <div className="text-2xl font-black">Live it.</div><div className="mt-1 text-sm text-slate-300">Don't just scroll past it.</div>
              <div className="mt-5 flex gap-1"><span className="h-1.5 w-8 rounded-full bg-violet-300"/><span className="h-1.5 w-3 rounded-full bg-white/30"/><span className="h-1.5 w-3 rounded-full bg-white/30"/></div>
            </div>
          </section>

          <section id="event-list" className="scroll-mt-24 pt-12">
            <div className="mb-6 flex flex-wrap items-end justify-between gap-4">
              <div><p className="eyebrow">THE LINEUP</p><h2 className="mt-1 text-3xl font-black tracking-tight">Discover events</h2><p className="mt-1 text-sm text-muted">A little something to look forward to.</p></div>
              <button className="btn-ghost" onClick={() => loadEvents()}><RefreshCw size={15}/> Refresh</button>
            </div>
            <div className="mb-7 rounded-3xl border border-slate-200 bg-white p-4 shadow-sm sm:p-5">
              <div className="mb-4 flex items-center gap-2 text-sm font-bold"><SlidersHorizontal size={17} className="text-brand"/> Find your kind of event</div>
              <div className="grid gap-3 sm:grid-cols-2 lg:grid-cols-4">
                <FilterInput label="Event name" value={filters.name} onChange={v=>setFilters({...filters,name:v})} placeholder="Search by name"/>
                <FilterInput label="Venue" value={filters.venue} onChange={v=>setFilters({...filters,venue:v})} placeholder="City or venue"/>
                <div><label className="field-label">Category</label><select className="field" value={filters.category} onChange={e=>setFilters({...filters,category:e.target.value})}><option value="">All categories</option>{categories.map(c=><option key={c}>{c}</option>)}{!categories.length && <><option>Music</option><option>Technology</option><option>Conference</option></>}</select></div>
                <FilterInput label="Minimum price (₹)" type="number" value={filters.minPrice} onChange={v=>setFilters({...filters,minPrice:v})} placeholder="0"/>
                <FilterInput label="Maximum price (₹)" type="number" value={filters.maxPrice} onChange={v=>setFilters({...filters,maxPrice:v})} placeholder="Any"/>
                <FilterInput label="From date" type="datetime-local" value={filters.startDate} onChange={v=>setFilters({...filters,startDate:v})}/>
                <FilterInput label="To date" type="datetime-local" value={filters.endDate} onChange={v=>setFilters({...filters,endDate:v})}/>
                <div className="flex items-end gap-2"><button className="btn-primary flex-1 justify-center" onClick={()=>loadEvents(filters)}><Search size={16}/> Search</button><button className="btn-ghost" title="Clear filters" onClick={()=>{setFilters(emptyFilters);loadEvents(emptyFilters);}}><X size={16}/></button></div>
              </div>
            </div>

            <div className="mb-4 flex items-center justify-between"><p className="text-sm font-semibold text-slate-500">{upcomingEvents.length} event{upcomingEvents.length===1?"":"s"} found</p></div>
            {!signedIn ? <Empty title="Sign in to explore events" text="Event listings require an authenticated account. Sign in or create an account to browse and book events."/> : loading ? <Loading/> : upcomingEvents.length ? <div className="grid gap-5 md:grid-cols-2 xl:grid-cols-3">{upcomingEvents.map((event,index)=><EventCard key={event.id} event={event} index={index} signedIn={signedIn} count={ticketCounts[event.id]||1} setCount={v=>setTicketCounts(s=>({...s,[event.id]:v}))} onBook={()=>book(event.id)} onSignIn={()=>{setActiveTab("auth");setAuthMode("login");}}/>)}</div> : <Empty title="No events found" text="Try changing your filters or check back soon."/>}
          </section>
        </>}

        {activeTab === "bookings" && <section className="mx-auto max-w-4xl pt-5"><p className="eyebrow">YOUR PLANS</p><h1 className="mt-1 text-3xl font-black">My bookings</h1><p className="mt-2 text-sm text-muted">Your tickets, all in one place.</p><div className="mt-7 space-y-4">{bookings.length ? bookings.map(b=><BookingCard key={b.id} booking={b} onCancel={()=>cancelBooking(b.id)}/>) : <Empty title="No bookings yet" text="Your next experience is waiting. Explore events to book a ticket."/>}</div></section>}

        {activeTab === "admin" && <section className="pt-5"><div className="flex flex-wrap items-end justify-between gap-4"><div><p className="eyebrow">EVENT MANAGEMENT</p><h1 className="mt-1 text-3xl font-black">Admin workspace</h1><p className="mt-2 text-sm text-muted">Create events, update details and manage available seats.</p></div><button className="btn-primary" onClick={()=>{setEditingId(null);setEventForm(blankEvent);setShowEventForm(v=>!v);}}><Plus size={17}/> Create event</button></div>
          <div className="mt-5 rounded-2xl border border-amber-200 bg-amber-50 p-4 text-sm text-amber-800"><ShieldCheck size={17} className="mr-2 inline"/> These actions require an ADMIN account. The backend checks permissions; a regular USER account will receive 403 Forbidden.</div>
          {showEventForm && <form onSubmit={saveEvent} className="mt-6 rounded-3xl border border-slate-200 bg-white p-5 shadow-sm"><div className="mb-4 flex items-center justify-between"><h3 className="font-extrabold">{editingId?"Update event":"Create an event"}</h3><button type="button" onClick={()=>setShowEventForm(false)}><X size={18}/></button></div><div className="grid gap-4 sm:grid-cols-2"><FormField label="Event name" value={eventForm.name} onChange={v=>setEventForm({...eventForm,name:v})} required/><FormField label="Venue" value={eventForm.venue} onChange={v=>setEventForm({...eventForm,venue:v})} required/><FormField label="Category" value={eventForm.category} onChange={v=>setEventForm({...eventForm,category:v})} required/><FormField label="Date and time" type="datetime-local" value={eventForm.eventDateTime} onChange={v=>setEventForm({...eventForm,eventDateTime:v})} required/><FormField label="Ticket price (₹)" type="number" min="0.01" step="0.01" value={eventForm.ticketPrice} onChange={v=>setEventForm({...eventForm,ticketPrice:v})} required/><FormField label="Available seats" type="number" min="0" step="1" value={eventForm.availableSeats} onChange={v=>setEventForm({...eventForm,availableSeats:v})} required/></div><button className="btn-primary mt-5" type="submit">{editingId?"Save changes":"Create event"}</button></form>}
          <div className="mt-7 overflow-hidden rounded-3xl border border-slate-200/80 bg-white shadow-sm"><div className="flex items-center justify-between border-b border-slate-100 px-5 py-4"><span className="font-extrabold">Current events</span><button className="btn-ghost" onClick={()=>loadAdminEvents()}><RefreshCw size={15}/> Refresh list</button></div>{adminEvents.length?adminEvents.map(ev=><div key={ev.id} className="flex flex-col gap-3 border-b border-slate-100 p-5 last:border-0 lg:flex-row lg:items-center lg:justify-between"><div><p className="font-bold">{ev.name}</p><p className="mt-1 text-xs text-muted">{ev.eventCode} · {ev.venue} · {ev.availableSeats} seats</p></div><div className="flex flex-wrap items-center gap-2"><input className="field w-24" type="number" min="1" placeholder="Seats" value={seatInputs[ev.id]||""} onChange={e=>setSeatInputs(s=>({...s,[ev.id]:e.target.value}))}/><button className="btn-ghost" onClick={()=>addSeats(ev.id)}>Add seats</button><button className="btn-ghost" onClick={()=>startEdit(ev)}>Edit</button><button className="btn-danger" onClick={()=>deleteEvent(ev.id)}>Delete</button></div></div>):<p className="p-6 text-sm text-muted">No events available. Create an event to see it listed here.</p>}</div>
        </section>}
      </main>
      <footer className="border-t border-slate-200 bg-white"><div className="mx-auto flex max-w-7xl flex-col gap-2 px-5 py-7 text-xs text-slate-400 sm:flex-row sm:items-center sm:justify-between lg:px-8"><span className="font-black tracking-tight text-slate-600">evently.</span><span>Discover experiences. Make memories.</span><span>Event Ticket Booking System</span></div></footer>
      <div className="fixed bottom-4 left-1/2 z-20 flex -translate-x-1/2 gap-1 rounded-2xl border border-slate-200 bg-white/95 p-1.5 shadow-xl backdrop-blur md:hidden">
        <MobileNav active={activeTab==="discover"} onClick={()=>setActiveTab("discover")} icon={<Sparkles size={17}/>}>Explore</MobileNav>
        {signedIn&&<MobileNav active={activeTab==="bookings"} onClick={()=>{setActiveTab("bookings");loadBookings();}} icon={<ClipboardList size={17}/>}>Bookings</MobileNav>}
        {signedIn&&<MobileNav active={activeTab==="admin"} onClick={()=>{setActiveTab("admin");loadAdminEvents();}} icon={<LayoutDashboard size={17}/>}>Admin</MobileNav>}
      </div>
    </div>
  );
}

function NavButton({active,onClick,icon,children}){return <button onClick={onClick} className={`inline-flex items-center gap-2 rounded-xl px-4 py-2.5 text-sm font-bold transition ${active?"bg-violet-50 text-brand":"text-slate-500 hover:bg-slate-50 hover:text-ink"}`}>{icon}{children}</button>}
function MobileNav({active,onClick,icon,children}){return <button onClick={onClick} className={`flex min-w-16 flex-col items-center gap-1 rounded-xl px-3 py-2 text-[10px] font-bold ${active?"bg-violet-50 text-brand":"text-slate-500"}`}>{icon}{children}</button>}
function FilterInput({label,value,onChange,placeholder,type="text"}){return <div><label className="field-label">{label}</label><input className="field" type={type} value={value} placeholder={placeholder} onChange={e=>onChange(e.target.value)}/></div>}
function FormField({label,value,onChange,type="text",...props}){return <div><label className="field-label">{label}</label><input className="field" type={type} value={value} onChange={e=>onChange(e.target.value)} {...props}/></div>}
function AuthPanel({mode,setMode,form,setForm,onSubmit,loading}){return <div className="mx-auto grid max-w-4xl overflow-hidden rounded-[2rem] border border-slate-200 bg-white shadow-soft md:grid-cols-2"><div className="relative overflow-hidden bg-ink p-8 text-white sm:p-10"><div className="absolute -right-16 -top-12 h-52 w-52 rounded-full bg-brand/40 blur-3xl"/><div className="relative"><span className="grid h-12 w-12 place-items-center rounded-2xl bg-white/10"><Ticket/></span><p className="eyebrow mt-10 text-violet-200">WELCOME TO EVENTLY</p><h1 className="mt-3 text-4xl font-black leading-tight">{mode==="login"?"Your next great memory starts here.":"Make room for more experiences."}</h1><p className="mt-4 text-sm leading-6 text-slate-300">Sign in to book tickets, manage your plans and explore what's happening.</p></div></div><form onSubmit={onSubmit} className="p-8 sm:p-10"><p className="eyebrow">{mode==="login"?"GOOD TO SEE YOU":"JOIN THE COMMUNITY"}</p><h2 className="mt-1 text-2xl font-black">{mode==="login"?"Sign in":"Create account"}</h2><p className="mt-2 text-sm text-muted">{mode==="login"?"Enter your details to continue.":"It only takes a minute to get started."}</p><div className="mt-7 space-y-4">{mode==="register"&&<FormField label="Full name" value={form.name} onChange={v=>setForm({...form,name:v})} required/>}<FormField label="Email address" type="email" value={form.email} onChange={v=>setForm({...form,email:v})} required/><FormField label="Password" type="password" value={form.password} onChange={v=>setForm({...form,password:v})} required/></div><button disabled={loading} className="btn-primary mt-7 w-full justify-center py-3">{loading?<LoaderCircle className="animate-spin" size={17}/>:null}{mode==="login"?"Sign in":"Create account"}</button><p className="mt-5 text-center text-sm text-muted">{mode==="login"?"New here?":"Already have an account?"} <button type="button" className="font-bold text-brand" onClick={()=>setMode(mode==="login"?"register":"login")}>{mode==="login"?"Create an account":"Sign in"}</button></p></form></div>}
function EventCard({event,index,signedIn,count,setCount,onBook,onSignIn}){const colors=["from-violet-500 to-indigo-600","from-cyan-500 to-blue-600","from-rose-500 to-orange-500","from-emerald-500 to-teal-600"];return <article style={{ animationDelay: `${index * 100}ms` }} className="group animate-event-enter overflow-hidden rounded-3xl border border-slate-200/80 bg-white shadow-sm transition-all duration-300 hover:-translate-y-2 hover:border-violet-200 hover:shadow-2xl"><div className={`relative flex h-40 items-end overflow-hidden bg-gradient-to-br ${colors[index%colors.length]} p-5 text-white`}><div className="absolute inset-0 bg-gradient-to-t from-slate-950/25 to-transparent opacity-70 transition-opacity duration-300 group-hover:opacity-100"/><div className="absolute -right-5 -top-10 h-40 w-40 rounded-full border-[22px] border-white/10"/><div className="absolute right-8 top-7 rotate-12 text-white/25"><Ticket size={74}/></div><span className="relative rounded-full border border-white/30 bg-white/15 px-3 py-1 text-xs font-bold backdrop-blur">{event.category||"Featured event"}</span><span className="absolute right-5 top-5 rounded-full bg-white/15 px-3 py-1 text-xs font-semibold backdrop-blur">{event.availableSeats} seats left</span></div><div className="p-5"><div className="flex items-start justify-between gap-3"><h3 className="text-xl font-black leading-tight">{event.name}</h3><span className="shrink-0 text-lg font-black text-brand">{money(event.ticketPrice)}</span></div><div className="mt-4 space-y-2 text-sm text-muted"><p className="flex items-center gap-2"><CalendarDays size={15} className="text-brand"/>{dateTime(event.eventDateTime)}</p><p className="flex items-center gap-2"><MapPin size={15} className="text-brand"/>{event.venue}</p><p className="flex items-center gap-2"><Armchair size={15} className="text-brand"/>{event.eventCode||`Event #${event.id}`}</p></div><div className="mt-5 flex items-center gap-2 border-t border-slate-100 pt-4"><div className="flex items-center rounded-xl border border-slate-200"><button aria-label="Decrease ticket quantity" className="rounded-l-xl px-3 py-2 text-slate-500 transition hover:bg-violet-50 hover:text-brand" onClick={()=>setCount(Math.max(1,Number(count)-1))}>−</button><span className="min-w-7 text-center text-sm font-bold">{count}</span><button aria-label="Increase ticket quantity" className="rounded-r-xl px-3 py-2 text-slate-500 transition hover:bg-violet-50 hover:text-brand" onClick={()=>setCount(Math.min(Number(event.availableSeats||1),Number(count)+1))}>+</button></div><button disabled={!event.availableSeats} onClick={signedIn?onBook:onSignIn} className="btn-primary flex-1 justify-center">{event.availableSeats?"Book tickets":"Sold out"} <ChevronRight size={16}/></button></div></div></article>}
function BookingCard({booking,onCancel}){const event=booking.event||{};const cancelled=booking.status==="CANCELLED";return <article className="group flex flex-col gap-4 rounded-3xl border border-slate-200/80 bg-white p-5 shadow-sm transition-all duration-300 hover:-translate-y-0.5 hover:border-violet-200 hover:shadow-soft sm:flex-row sm:items-center sm:justify-between"><div className="flex items-start gap-4"><div className="grid h-12 w-12 shrink-0 place-items-center rounded-2xl bg-violet-50 text-brand"><Ticket/></div><div><div className="flex flex-wrap items-center gap-2"><h3 className="font-extrabold">{event.name||"Event booking"}</h3><span className={`rounded-full px-2.5 py-1 text-[10px] font-black uppercase tracking-wider ${cancelled?"bg-rose-50 text-rose-600":"bg-emerald-50 text-emerald-700"}`}>{booking.status}</span></div><p className="mt-1 text-xs text-muted">{event.venue||"Venue"} · {dateTime(event.eventDateTime)}</p><p className="mt-2 text-sm font-semibold">{booking.tickets} ticket(s) · {money(booking.totalPrice)}</p><p className="mt-1 text-[11px] text-slate-400">Booking #{booking.id} · {booking.bookingTime?dateTime(booking.bookingTime):""}</p></div></div>{!cancelled&&<button onClick={onCancel} className="btn-danger self-start sm:self-center">Cancel booking</button>}</article>}
function Empty({title,text}){return <div className="rounded-3xl border border-dashed border-slate-300 bg-white px-6 py-14 text-center"><span className="mx-auto grid h-14 w-14 place-items-center rounded-2xl bg-violet-50 text-brand"><CalendarDays size={25}/></span><h3 className="mt-4 text-lg font-black">{title}</h3><p className="mt-1 text-sm text-muted">{text}</p></div>}
function Loading(){return <div className="flex items-center justify-center gap-3 py-16 text-sm font-semibold text-muted"><LoaderCircle className="animate-spin text-brand"/> Loading events…</div>}
export default App;