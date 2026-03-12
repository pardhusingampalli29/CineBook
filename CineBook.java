import java.util.*;
import java.text.SimpleDateFormat;

/**
 * ╔══════════════════════════════════════════════════════╗
 * ║   CineBook — Java Console Edition  (~380 lines)     ║
 * ║   Exact replica of HTML CineBook app features       ║
 * ╠══════════════════════════════════════════════════════╣
 * ║  DSA CONCEPTS USED:                                 ║
 * ║  • Singly Linked List  → Movie catalogue            ║
 * ║  • Stack (LinkedList)  → Infix→Postfix, Balance     ║
 * ║  • Circular Queue      → Seat confirmation          ║
 * ║  • Hash Table (Sep.Chain+Rehash) → Seat store       ║
 * ║  • Binary Max-Heap     → Show priority demo         ║
 * ║  • Linear Search O(n)  → User login                 ║
 * ║  • Binary Search O(logn) → Movie title lookup       ║
 * ║  • Bubble/Insertion/Selection Sort  O(n²)           ║
 * ║  • Merge Sort / Quick Sort  O(n logn)               ║
 * ╚══════════════════════════════════════════════════════╝
 *  COMPILE:  javac CineBook.java
 *  RUN:      java  CineBook
 */
public class CineBook {

    /* ══ SINGLY LINKED LIST ══════════════════════════════ */
    static class Node<T> { T d; Node<T> nx; Node(T d){this.d=d;} }
    static class SLL<T> {
        Node<T> head; int sz;
        void add(T d){Node<T> n=new Node<>(d);if(head==null)head=n;else{Node<T> c=head;while(c.nx!=null)c=c.nx;c.nx=n;}sz++;}
        void removeIf(java.util.function.Predicate<T> p){
            while(head!=null&&p.test(head.d)){head=head.nx;sz--;}
            Node<T> c=head;while(c!=null&&c.nx!=null){if(p.test(c.nx.d)){c.nx=c.nx.nx;sz--;}else c=c.nx;}}
        List<T> list(){List<T> l=new ArrayList<>();Node<T> c=head;while(c!=null){l.add(c.d);c=c.nx;}return l;}
    }

    /* ══ STACK via Linked List ═══════════════════════════ */
    static class Stack<T> {
        Node<T> top;
        void push(T d){Node<T> n=new Node<>(d);n.nx=top;top=n;}
        T pop(){if(top==null)throw new EmptyStackException();T d=top.d;top=top.nx;return d;}
        T peek(){return top==null?null:top.d;}
        boolean empty(){return top==null;}
        /* Infix → Postfix Conversion */
        static String postfix(String e){Stack<Character> s=new Stack<>();StringBuilder o=new StringBuilder();
            for(char c:e.toCharArray()){if(Character.isLetterOrDigit(c))o.append(c);
                else if(c=='(')s.push(c);
                else if(c==')'){while(!s.empty()&&s.peek()!='(')o.append(s.pop());if(!s.empty())s.pop();}
                else{while(!s.empty()&&pr(c)<=pr(s.peek()))o.append(s.pop());s.push(c);}}
            while(!s.empty())o.append(s.pop());return o.toString();}
        static int pr(char c){return switch(c){case'+','-'->1;case'*','/'->2;case'^'->3;default->-1;};}
        /* Balance Symbols Check */
        static boolean balanced(String e){Stack<Character> s=new Stack<>();
            for(char c:e.toCharArray()){if("([{".indexOf(c)>=0)s.push(c);
                else if(")]}".indexOf(c)>=0){if(s.empty())return false;
                    char t=s.pop();if((c==')'&&t!='(')||(c==']'&&t!='[')||(c=='}'&&t!='{'))return false;}}
            return s.empty();}
    }

    /* ══ CIRCULAR QUEUE ══════════════════════════════════ */
    static class CQ<T> {
        Object[]a;int f=-1,r=-1,sz,cap;
        CQ(int c){cap=c;a=new Object[c];}
        void enq(T v){if(sz==cap)throw new RuntimeException("Full");r=(r+1)%cap;a[r]=v;if(f<0)f=0;sz++;}
        @SuppressWarnings("unchecked")T deq(){if(sz==0)throw new RuntimeException("Empty");
            T v=(T)a[f];f=(f+1)%cap;sz--;if(sz==0){f=-1;r=-1;}return v;}
        boolean empty(){return sz==0;}
    }

    /* ══ HASH TABLE — Separate Chaining + Rehashing ══════ */
    static class HMap<K,V> {
        int CAP=16;List<Object[]>[]t;int sz;
        @SuppressWarnings("unchecked")HMap(){t=new List[CAP];}
        int h(K k){return Math.abs(k.hashCode()%CAP);}
        void put(K k,V v){int i=h(k);if(t[i]==null)t[i]=new ArrayList<>();
            for(Object[]e:t[i])if(e[0].equals(k)){e[1]=v;return;}
            t[i].add(new Object[]{k,v});sz++;if((double)sz/CAP>0.75)rehash();}
        @SuppressWarnings("unchecked")V get(K k){int i=h(k);if(t[i]==null)return null;
            for(Object[]e:t[i])if(e[0].equals(k))return(V)e[1];return null;}
        boolean has(K k){return get(k)!=null;}
        @SuppressWarnings("unchecked")void rehash(){List<Object[]>[]old=t;CAP*=2;t=new List[CAP];sz=0;
            for(List<Object[]>c:old)if(c!=null)for(Object[]e:c)put((K)e[0],(V)e[1]);}
    }

    /* ══ BINARY MAX-HEAP ════════════════════════════════ */
    static class MaxHeap {
        int[]h=new int[64];int sz;
        void ins(int v){h[++sz]=v;int i=sz;while(i>1&&h[i]>h[i/2]){int t=h[i];h[i]=h[i/2];h[i/2]=t;i/=2;}}
        int max(){return h[1];}
        void del(){h[1]=h[sz--];int i=1;while(true){int l=2*i,r=2*i+1,m=i;
            if(l<=sz&&h[l]>h[m])m=l;if(r<=sz&&h[r]>h[m])m=r;
            if(m==i)break;int t=h[i];h[i]=h[m];h[m]=t;i=m;}}
        boolean empty(){return sz==0;}
    }

    /* ══ DATA MODELS ════════════════════════════════════ */
    static class Movie {
        String id,title,genre,lang;String[]cast,moods,times;
        Movie(String id,String t,String g,String l,String[]c,String[]m,String[]ti)
        {this.id=id;title=t;genre=g;lang=l;cast=c;moods=m;times=ti;}
        boolean hasMood(String m){for(String x:moods)if(x.equals(m))return true;return false;}
    }
    static class User    {String u,p,role;User(String u,String p,String r){this.u=u;this.p=p;role=r;}}
    static class Booking {String id,user,title,lang,theatre,time,date,group;
                          String[]seats,snacks;int total,split;}

    /* ══ SORTING ALGORITHMS ═════════════════════════════ */
    static void bubble(List<Movie>a){int n=a.size();
        for(int i=0;i<n-1;i++)for(int j=0;j<n-i-1;j++)
            if(a.get(j).title.compareToIgnoreCase(a.get(j+1).title)>0)Collections.swap(a,j,j+1);}

    static void insertion(List<Movie>a){for(int i=1;i<a.size();i++){Movie k=a.get(i);int j=i-1;
        while(j>=0&&a.get(j).title.compareToIgnoreCase(k.title)>0){a.set(j+1,a.get(j));j--;}a.set(j+1,k);}}

    static void selection(List<Movie>a){for(int i=0;i<a.size()-1;i++){int m=i;
        for(int j=i+1;j<a.size();j++)if(a.get(j).title.compareToIgnoreCase(a.get(m).title)<0)m=j;
        Collections.swap(a,i,m);}}

    static void merge(List<Movie>a,int l,int r){if(l>=r)return;int m=(l+r)/2;
        merge(a,l,m);merge(a,m+1,r);
        List<Movie>L=new ArrayList<>(a.subList(l,m+1)),R=new ArrayList<>(a.subList(m+1,r+1));
        int i=0,j=0,k=l;
        while(i<L.size()&&j<R.size())a.set(k++,L.get(i).title.compareToIgnoreCase(R.get(j).title)<=0?L.get(i++):R.get(j++));
        while(i<L.size())a.set(k++,L.get(i++));while(j<R.size())a.set(k++,R.get(j++));}

    static void quick(List<Movie>a,int lo,int hi){if(lo>=hi)return;
        Movie pv=a.get(hi);int i=lo-1;
        for(int j=lo;j<hi;j++)if(a.get(j).title.compareToIgnoreCase(pv.title)<=0)Collections.swap(a,++i,j);
        Collections.swap(a,i+1,hi);quick(a,lo,i);quick(a,i+2,hi);}

    /* ══ SEARCH ALGORITHMS ══════════════════════════════ */
    static User linSearch(List<User>us,String u,String p)          // O(n)
        {for(User x:us)if(x.u.equals(u)&&x.p.equals(p))return x;return null;}
    static int binSearch(List<Movie>s,String t){                   // O(log n)
        int lo=0,hi=s.size()-1;
        while(lo<=hi){int m=(lo+hi)/2;int c=s.get(m).title.compareToIgnoreCase(t);
            if(c==0)return m;else if(c<0)lo=m+1;else hi=m-1;}return -1;}

    /* ══ APP STATE ══════════════════════════════════════ */
    static SLL<Movie> movies=new SLL<>();static SLL<User> users=new SLL<>();
    static SLL<Booking> bookings=new SLL<>();
    static HMap<String,Set<String>> seatStore=new HMap<>();
    static User cu=null;static Movie sm=null;static String st="";
    static Set<String> ss=new LinkedHashSet<>();
    static String fLang="",fMood="",grpName=null;static int grpSz=1;
    static Scanner sc=new Scanner(System.in);

    static void seed(){
        users.add(new User("user","1234","user"));
        users.add(new User("admin","admin123","admin"));
        movies.add(new Movie("m1","Kalki 2898 AD","Sci-Fi Action","Telugu",
            new String[]{"Prabhas","Deepika","Amitabh","Kamal"},new String[]{"action"},
            new String[]{"10:00 AM","1:30 PM","4:00 PM","7:30 PM"}));
        movies.add(new Movie("m2","Hanu-Man","Fantasy","Telugu",
            new String[]{"Teja Sajja","Amritha","Varalaxmi"},new String[]{"happy","action"},
            new String[]{"9:45 AM","12:30 PM","3:45 PM","8:15 PM"}));
        movies.add(new Movie("m3","3 Idiots","Comedy Drama","Hindi",
            new String[]{"Aamir Khan","Madhavan","Sharman","Kareena"},new String[]{"happy"},
            new String[]{"11:00 AM","2:00 PM","6:00 PM"}));
        movies.add(new Movie("m4","Barfi!","Romantic Comedy","Hindi",
            new String[]{"Ranbir Kapoor","Priyanka","Ileana"},new String[]{"romantic","sad"},
            new String[]{"10:30 AM","1:00 PM","5:00 PM"}));
        movies.add(new Movie("m5","Pursuit of Happyness","Biographical Drama","English",
            new String[]{"Will Smith","Jaden Smith"},new String[]{"sad"},
            new String[]{"12:00 PM","4:30 PM","9:00 PM"}));
        movies.add(new Movie("m6","Top Gun: Maverick","Action Drama","English",
            new String[]{"Tom Cruise","Miles Teller","Jennifer"},new String[]{"action","happy"},
            new String[]{"9:30 AM","1:15 PM","4:45 PM","8:45 PM"}));
        movies.add(new Movie("m7","Hi Nanna","Romantic Drama","Telugu",
            new String[]{"Nani","Mrunal Thakur","Kiara"},new String[]{"romantic"},
            new String[]{"10:15 AM","1:45 PM","6:30 PM"}));
    }

    /* ══ HELPERS ════════════════════════════════════════ */
    static String in(String p){System.out.print(p);return sc.nextLine().trim();}
    static void hr(){System.out.println("─".repeat(58));}
    static void hdr(String t){hr();System.out.println("  "+t);hr();}
    static List<Movie> filtered(){List<Movie>out=new ArrayList<>();
        for(Movie m:movies.list()){
            if(!fLang.isEmpty()&&!m.lang.equalsIgnoreCase(fLang))continue;
            if(!fMood.isEmpty()&&!m.hasMood(fMood))continue;out.add(m);}return out;}

    /* ══ AUTH ═══════════════════════════════════════════ */
    static void auth(){
        while(cu==null){hdr("🎬  CineBook — Smart Movie Booking");
            System.out.println("  1) Login    2) Register    0) Exit");
            switch(in("> ")){
                case"1"->{String u=in("Username: "),p=in("Password: ");
                    cu=linSearch(users.list(),u,p);            // LINEAR SEARCH O(n)
                    if(cu==null)System.out.println("❌ Invalid credentials.");
                    else System.out.println("✅ Welcome, "+cu.u+" ("+cu.role+")");}
                case"2"->{String u=in("New username: "),p=in("New password: ");
                    if(u.isEmpty()||p.isEmpty()){System.out.println("Fill both fields.");break;}
                    if(users.list().stream().anyMatch(x->x.u.equals(u))){System.out.println("Username exists.");break;}
                    users.add(new User(u,p,"user"));System.out.println("✅ Account created! Please login.");}
                case"0"->{System.out.println("Goodbye!");System.exit(0);}}}
    }

    /* ══ MAIN MENU ══════════════════════════════════════ */
    static void app(){
        while(cu!=null){hdr("🎬  CineBook  |  "+cu.u+"  ("+cu.role+")");
            System.out.println("  1) Browse & Select Movie     2) Seat Map & Confirm Booking");
            System.out.println("  3) Set Friend Group          4) My Booking History");
            System.out.println("  5) Mood/Language Filter       6) Sort Movies");
            System.out.println("  7) Search Movie (Binary)     8) DSA Demo");
            if(cu.role.equals("admin"))System.out.println("  9) Admin Panel");
            System.out.println("  0) Logout");
            switch(in("> ")){
                case"1"->browse(); case"2"->seatBook();
                case"3"->setGroup(); case"4"->history();
                case"5"->filter(); case"6"->sortMenu();
                case"7"->search(); case"8"->dsaDemo();
                case"9"->{if(cu.role.equals("admin"))adminPanel();}
                case"0"->{cu=null;sm=null;st="";ss.clear();grpName=null;grpSz=1;}}}
    }

    /* ══ BROWSE MOVIES (Quick Sort) ══════════════════════ */
    static void browse(){
        List<Movie>list=filtered();if(list.isEmpty()){System.out.println("No movies match filter.");return;}
        quick(list,0,list.size()-1);                         // QUICK SORT by title
        hdr("🎬  Movies  (sorted alphabetically)");
        for(int i=0;i<list.size();i++){Movie m=list.get(i);
            System.out.printf("  %d) %-28s [%-20s| %-8s] Moods:%s%n",i+1,m.title,m.genre,m.lang,String.join(",",m.moods));}
        String ch=in("Pick # (0=back): ");if(ch.equals("0"))return;
        try{Movie m=list.get(Integer.parseInt(ch)-1);
            System.out.println("  Language : "+m.lang);
            System.out.println("  Cast     : "+String.join(", ",m.cast));
            System.out.println("  Times    : "+String.join("  |  ",m.times));
            String t=in("Enter exact time: ");
            boolean ok=false;for(String x:m.times)if(x.equals(t)){ok=true;break;}
            if(!ok){System.out.println("Invalid time.");return;}
            sm=m;st=t;ss.clear();System.out.println("✅ Selected: "+m.title+" @ "+t);
        }catch(Exception e){System.out.println("Invalid choice.");}
    }

    /* ══ SEAT MAP + BOOK (CircularQueue + HashTable) ═════ */
    static void seatBook(){
        if(sm==null){System.out.println("Select a movie first (option 1).");return;}
        String[]th={"Prasads Multiplex","AMB Cinemas","AAA Cinemas"};
        for(int i=0;i<th.length;i++)System.out.println("  "+(i+1)+") "+th[i]);
        int ti=0;try{ti=Integer.parseInt(in("Theatre (1-3): "))-1;}catch(Exception e){}
        if(ti<0||ti>2)ti=0;
        String theatre=th[ti],key=sm.id+"|"+theatre+"|"+st;
        Set<String>booked=seatStore.has(key)?seatStore.get(key):new HashSet<>();
        // Circular Queue iterates rows for seat display
        CQ<String>rowQ=new CQ<>(6);
        for(String r:new String[]{"A","B","C","D","E","F"})rowQ.enq(r);
        hdr("🎭  "+sm.title+" | "+st+" | "+theatre);
        System.out.println("  [G]=Available  [X]=Booked  [*]=Selected\n");
        while(!rowQ.empty()){String r=rowQ.deq();System.out.print("  "+r+" | ");
            for(int c=1;c<=8;c++){String id=r+c;
                System.out.printf("%-4s",booked.contains(id)?"[X]":ss.contains(id)?"[*]":"[G]");}
            System.out.println();}
        String raw=in("\n  Toggle seats (e.g. A1 B3, blank=done): ");
        if(!raw.isEmpty())for(String s:raw.split("\\s+"))
            {if(booked.contains(s)){System.out.println("  "+s+" already booked!");}
             else if(ss.contains(s))ss.remove(s);else ss.add(s);}
        if(ss.isEmpty()){System.out.println("No seats selected.");return;}
        int snkCost=0;List<String>snkN=new ArrayList<>();
        String sn=in("Snacks — 1)Popcorn₹150  2)ColdDrink₹100  3)Combo₹180 (e.g.13/blank): ");
        if(sn.contains("1")){snkCost+=150;snkN.add("Popcorn ₹150");}
        if(sn.contains("2")){snkCost+=100;snkN.add("Cold Drink ₹100");}
        if(sn.contains("3")){snkCost+=180;snkN.add("Combo ₹180");}
        int tot=ss.size()*250+snkCost;
        if(in("Student Discount 10%? (y/n): ").equalsIgnoreCase("y"))tot=(int)(tot*0.9);
        if(in("Coupon (MOVIE10/blank): ").equalsIgnoreCase("MOVIE10"))tot=(int)(tot*0.9);
        System.out.printf("  Seats:%s | Total:₹%d | Split(%d):₹%d each%n",String.join(",",ss),tot,grpSz,tot/grpSz);
        if(!in("Confirm? (y/n): ").equalsIgnoreCase("y")){System.out.println("Cancelled.");return;}
        // Confirm via Circular Queue dequeue — DSA application
        Set<String>nb=new HashSet<>(booked);
        CQ<String>cq=new CQ<>(ss.size());for(String s:ss)cq.enq(s);
        while(!cq.empty())nb.add(cq.deq());
        seatStore.put(key,nb);                               // stored in HASH TABLE
        Booking b=new Booking();b.id="BK"+System.currentTimeMillis();b.user=cu.u;
        b.title=sm.title;b.lang=sm.lang;b.theatre=theatre;b.time=st;
        b.seats=ss.toArray(new String[0]);b.snacks=snkN.toArray(new String[0]);
        b.total=tot;b.split=grpSz;b.group=grpName==null?"":grpName;
        b.date=new SimpleDateFormat("dd/MM/yyyy HH:mm:ss").format(new Date());
        bookings.add(b);
        System.out.println("\n  ╔══════════════════════════════════════════╗");
        System.out.println("  ║           🎟  BOOKING CONFIRMED          ║");
        System.out.println("  ╠══════════════════════════════════════════╣");
        System.out.printf ("  ║  Ticket  : %-30s║%n",b.id);
        System.out.printf ("  ║  Movie   : %-30s║%n",b.title);
        System.out.printf ("  ║  Language: %-30s║%n",b.lang);
        System.out.printf ("  ║  Theatre : %-30s║%n",b.theatre);
        System.out.printf ("  ║  Time    : %-30s║%n",b.time);
        System.out.printf ("  ║  Seats   : %-30s║%n",String.join(",",b.seats));
        System.out.printf ("  ║  Snacks  : %-30s║%n",b.snacks.length==0?"None":String.join(",",b.snacks));
        System.out.printf ("  ║  Total   : \u20b9%-29d\u2551%n",b.total);
        System.out.printf ("  ║  Split   : \u20b9%-5d \u00d7 %-22d\u2551%n",b.total/b.split,b.split);
        System.out.printf ("  ║  Date    : %-30s║%n",b.date);
        System.out.println("  ╚══════════════════════════════════════════╝");
        ss.clear();sm=null;st="";
    }

    /* ══ FRIEND GROUP ═══════════════════════════════════ */
    static void setGroup(){String n=in("Group name: ");if(n.isEmpty())return;
        String m=in("Member names comma-sep (blank=just you): ");
        List<String>mem=new ArrayList<>();mem.add(cu.u);
        if(!m.isEmpty())for(String x:m.split(","))mem.add(x.trim());
        grpName=n;grpSz=mem.size();
        System.out.println("✅ Group '"+n+"' | "+grpSz+" member(s): "+String.join(", ",mem));}

    /* ══ HISTORY (Merge Sort) ════════════════════════════ */
    static void history(){List<Booking>mine=new ArrayList<>();
        for(Booking b:bookings.list())if(b.user.equals(cu.u))mine.add(b);
        if(mine.isEmpty()){System.out.println("No bookings yet.");return;}
        mergeB(mine,0,mine.size()-1);Collections.reverse(mine); // MERGE SORT
        hdr("📋  My Booking History");
        for(Booking b:mine){
            System.out.printf("  %-14s %-26s %-9s Seats:%-10s ₹%d%n",b.id,b.title,b.time,String.join(",",b.seats),b.total);
            System.out.printf("  %-14s Lang:%-8s Theatre:%-20s %s%n%n","",b.lang,b.theatre,b.date);}
    }
    static void mergeB(List<Booking>a,int l,int r){if(l>=r)return;int m=(l+r)/2;
        mergeB(a,l,m);mergeB(a,m+1,r);
        List<Booking>L=new ArrayList<>(a.subList(l,m+1)),R=new ArrayList<>(a.subList(m+1,r+1));
        int i=0,j=0,k=l;
        while(i<L.size()&&j<R.size())a.set(k++,L.get(i).date.compareTo(R.get(j).date)<=0?L.get(i++):R.get(j++));
        while(i<L.size())a.set(k++,L.get(i++));while(j<R.size())a.set(k++,R.get(j++));}

    /* ══ MOOD / LANGUAGE FILTER ══════════════════════════ */
    static void filter(){fLang=in("Language (Telugu/Hindi/English  blank=all): ");
        fMood=in("Mood (happy/sad/romantic/action  blank=all): ").toLowerCase();
        String hint=switch(fMood){case"happy"->"Comedy & feel-good";case"sad"->"Drama & emotional";
            case"romantic"->"Love & relationship";case"action"->"High-energy action";default->"All moods";};
        System.out.println("  Suggestion: "+hint+" | Language: "+(fLang.isEmpty()?"All":fLang));
        browse();}

    /* ══ SORT MENU ═══════════════════════════════════════ */
    static void sortMenu(){hdr("📊  Sort Movies by Title");
        System.out.println("  1)Bubble O(n²)   2)Insertion O(n²)   3)Selection O(n²)");
        System.out.println("  4)Merge O(n logn)  5)Quick O(n logn)");
        String c=in("> ");List<Movie>list=new ArrayList<>(movies.list());
        long t0=System.nanoTime();
        switch(c){case"1"->bubble(list);case"2"->insertion(list);case"3"->selection(list);
            case"4"->merge(list,0,list.size()-1);case"5"->quick(list,0,list.size()-1);
            default->{System.out.println("Invalid.");return;}}
        System.out.printf("  Sorted %d movies in %d ns%n%n",list.size(),System.nanoTime()-t0);
        for(Movie m:list)System.out.printf("  %-30s [%s | %s]%n",m.title,m.lang,m.genre);}

    /* ══ BINARY SEARCH ══════════════════════════════════ */
    static void search(){List<Movie>sorted=new ArrayList<>(movies.list());
        quick(sorted,0,sorted.size()-1);                     // must sort first
        String q=in("Title (exact, case-insensitive): ");
        int idx=binSearch(sorted,q);                         // BINARY SEARCH O(log n)
        if(idx<0){System.out.println("❌ Not found.");return;}
        Movie m=sorted.get(idx);
        System.out.println("✅ Found at sorted index "+idx);
        System.out.println("   Title    : "+m.title+"   Language: "+m.lang);
        System.out.println("   Genre    : "+m.genre);
        System.out.println("   Cast     : "+String.join(", ",m.cast));
        System.out.println("   Timings  : "+String.join(", ",m.times));
        System.out.println("   Moods    : "+String.join(", ",m.moods));}

    /* ══ DSA DEMO ═══════════════════════════════════════ */
    static void dsaDemo(){hdr("🔬  DSA Demo");
        System.out.println("  ── Stack: Infix → Postfix ──────────────────");
        for(String e:new String[]{"a+b*(c-d)","p^q+r*s-t","a+b*c^d-e"})
            System.out.println("  "+e+" → "+Stack.postfix(e));
        System.out.println("  ── Stack: Balance Symbols ──────────────────");
        for(String s:new String[]{"(a+[b*{c}])","([)]","((a+b))","{{[()]}}","(("})
            System.out.println("  \""+s+"\" → "+(Stack.balanced(s)?"✅ balanced":"❌ NOT balanced"));
        System.out.println("  ── Max-Heap (Binary) extract order ─────────");
        MaxHeap h=new MaxHeap();for(int v:new int[]{40,10,50,20,30,60,15})h.ins(v);
        System.out.print("  ");while(!h.empty()){System.out.print(h.max()+" ");h.del();}System.out.println();
        System.out.println("  ── Hash Table: Separate Chaining ───────────");
        HMap<String,String>demo=new HMap<>();
        demo.put("A1","booked");demo.put("B3","reserved");demo.put("C5","booked");
        System.out.println("  hash(A1)="+Math.abs("A1".hashCode()%16)
            +"  get(A1)="+demo.get("A1")+"  get(D2)="+demo.get("D2"));
        System.out.println("  ── Binary Search ───────────────────────────");
        List<Movie>s=new ArrayList<>(movies.list());quick(s,0,s.size()-1);
        System.out.println("  Search '3 Idiots'         → idx "+binSearch(s,"3 Idiots"));
        System.out.println("  Search 'Hi Nanna'         → idx "+binSearch(s,"Hi Nanna"));
        System.out.println("  Search 'Ghost (unknown)'  → idx "+binSearch(s,"Ghost"));}

    /* ══ ADMIN PANEL ════════════════════════════════════ */
    static void adminPanel(){hdr("🛠  Admin Panel");
        System.out.println("  1) Add Movie   2) Remove Movie   3) Update Timings   0) Back");
        switch(in("> ")){
            case"1"->{String t=in("Title: "),g=in("Genre: "),l=in("Language: ");
                if(t.isEmpty()||g.isEmpty()||l.isEmpty()){System.out.println("Fill title/genre/language.");break;}
                movies.add(new Movie("m"+System.currentTimeMillis(),t,g,l,
                    in("Cast (comma): ").split(","),in("Moods (comma): ").toLowerCase().split(","),
                    in("Timings (comma): ").split(",")));System.out.println("✅ Movie added.");}
            case"2"->{List<Movie>list=movies.list();
                for(int i=0;i<list.size();i++)System.out.println("  "+(i+1)+") "+list.get(i).title);
                try{int idx=Integer.parseInt(in("Remove #: "))-1;String rid=list.get(idx).id;
                    movies.removeIf(m->m.id.equals(rid));
                    if(sm!=null&&sm.id.equals(rid)){sm=null;st="";ss.clear();}
                    System.out.println("✅ Removed.");}catch(Exception e){System.out.println("Invalid.");}}
            case"3"->{List<Movie>list=movies.list();
                for(int i=0;i<list.size();i++)System.out.println("  "+(i+1)+") "+list.get(i).title);
                try{int idx=Integer.parseInt(in("Movie #: "))-1;
                    list.get(idx).times=in("New timings comma-sep: ").split(",");
                    System.out.println("✅ Timings updated.");}catch(Exception e){System.out.println("Invalid.");}}}}

    /* ══ MAIN ═══════════════════════════════════════════ */
    public static void main(String[]args){
        seed();
        System.out.println("\n  ╔══════════════════════════════════════════════╗");
        System.out.println("  ║   🎬  CineBook — Java Console Edition       ║");
        System.out.println("  ║   DSA: LinkedList · Stack · Heap · HashTable ║");
        System.out.println("  ║   Search: Linear+Binary  |  Sort: 5 algos   ║");
        System.out.println("  ╚══════════════════════════════════════════════╝\n");
        while(true){auth();if(cu!=null)app();}
    }
}
