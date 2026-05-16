// Import this data to Firestore
// Run: npx -y firestore-import firebase-data.json

const brokers = [
  { id: "broker1", name: "Rajesh Sharma", phoneNumber: "+919876543210" },
  { id: "broker2", name: "Priya Verma", phoneNumber: "+919876543211" },
  { id: "broker3", name: "Amit Patel", phoneNumber: "+919876543212" },
  { id: "broker4", name: "Sneha Gupta", phoneNumber: "+919876543213" },
  { id: "broker5", name: "Vikram Singh", phoneNumber: "+919876543214" },
  { id: "broker6", name: "Neha Joshi", phoneNumber: "+919876543215" },
  { id: "broker7", name: "Rahul Deshmukh", phoneNumber: "+919876543216" },
  { id: "broker8", name: "Kavita Nair", phoneNumber: "+919876543217" },
  { id: "broker9", name: "Suresh Iyer", phoneNumber: "+919876543218" },
  { id: "broker10", name: "Pooja Thakur", phoneNumber: "+919876543219" },
  { id: "broker11", name: "Manish Agrawal", phoneNumber: "+919876543220" },
  { id: "broker12", name: "Anjali Pandey", phoneNumber: "+919876543221" },
  { id: "broker13", name: "Deepak Shukla", phoneNumber: "+919876543222" },
  { id: "broker14", name: "Ritu Mishra", phoneNumber: "+919876543223" },
  { id: "broker15", name: "Sanjay Tiwari", phoneNumber: "+919876543224" },
  { id: "broker16", name: "Meena Kulkarni", phoneNumber: "+919876543225" },
  { id: "broker17", name: "Anil Gore", phoneNumber: "+919876543226" },
  { id: "broker18", name: "Shweta Bhatt", phoneNumber: "+919876543227" },
  { id: "broker19", name: "Prakash Jadhav", phoneNumber: "+919876543228" },
  { id: "broker20", name: "Sakshi Chavan", phoneNumber: "+919876543229" }
];

const properties = [
  {
    id: "prop1", title: "Luxury 3BHK Flat in Civil Lines", type: "flat", price: 8500000,
    location: "Civil Lines, Nagpur", area: "1450 sq ft",
    description: "Beautiful 3 bedroom apartment in premium society. 24/7 security, parking, near Airport.",
    imageUrls: ["https://images.unsplash.com/photo-1512917774080-9991f1c4c750?w=800"],
    vastu: { facingDirection: "North", entranceDirection: "North-East", isVastuCompliant: true },
    brokerId: "broker1"
  },
  {
    id: "prop2", title: "Residential Plot in Jamtha", type: "plot", price: 4500000,
    location: "Jamtha, Nagpur", area: "2400 sq ft",
    description: "Prime residential plot in Jamtha. Clear title, all utilities available.",
    imageUrls: ["https://images.unsplash.com/photo-1598228723793-52759bba239c?w=800"],
    vastu: { facingDirection: "East", entranceDirection: "East", isVastuCompliant: true },
    brokerId: "broker2"
  },
  {
    id: "prop3", title: "Spacious Independent House in Dharampeth", type: "house", price: 15000000,
    location: "Dharampeth, Nagpur", area: "3200 sq ft",
    description: "Double story independent house with 4 bedrooms, spacious living room.",
    imageUrls: ["https://images.unsplash.com/photo-1600585154340-be6161a56a0c?w=800"],
    vastu: { facingDirection: "South", entranceDirection: "South-East", isVastuCompliant: false },
    brokerId: "broker3"
  },
  {
    id: "prop4", title: "Modern 2BHK Flat in Laxmi Nagar", type: "flat", price: 4200000,
    location: "Laxmi Nagar, Nagpur", area: "980 sq ft",
    description: "Affordable 2BHK in prime location. Good ventilation, near railway station.",
    imageUrls: ["https://images.unsplash.com/photo-1522708323590-d24dbb6b0267?w=800"],
    vastu: { facingDirection: "West", entranceDirection: "North", isVastuCompliant: false },
    brokerId: "broker1"
  },
  {
    id: "prop5", title: "Commercial Plot on Amravati Road", type: "plot", price: 12000000,
    location: "Amravati Road, Nagpur", area: "2500 sq ft",
    description: "Excellent commercial plot on main road. High footfall area.",
    imageUrls: ["https://images.unsplash.com/photo-1486406146926-c627a92ad1ab?w=800"],
    vastu: { facingDirection: "North", entranceDirection: "North", isVastuCompliant: true },
    brokerId: "broker2"
  },
  {
    id: "prop6", title: "Cozy 4BHK Villa in Ramdaspeth", type: "house", price: 18000000,
    location: "Ramdaspeth, Nagpur", area: "2800 sq ft",
    description: "Elegant villa in premium society. Clubhouse access, 24/7 security.",
    imageUrls: ["https://images.unsplash.com/photo-1613490493576-7fde63acd811?w=800"],
    vastu: { facingDirection: "East", entranceDirection: "East", isVastuCompliant: true },
    brokerId: "broker3"
  },
  {
    id: "prop7", title: "Budget 1BHK Flat in Manewada", type: "flat", price: 1800000,
    location: "Manewada, Nagpur", area: "450 sq ft",
    description: "Affordable 1BHK flat for first-time buyers. Good connectivity.",
    imageUrls: ["https://images.unsplash.com/photo-1493809842364-78817add7ffb?w=800"],
    vastu: { facingDirection: "South", entranceDirection: "South-West", isVastuCompliant: false },
    brokerId: "broker1"
  },
  {
    id: "prop8", title: "Agricultural Land in Kamptee Road", type: "plot", price: 3500000,
    location: "Kamptee Road, Nagpur", area: "2 acres",
    description: "Fertile agricultural land with water connection.",
    imageUrls: ["https://images.unsplash.com/photo-1500382017468-9049fed747ef?w=800"],
    vastu: { facingDirection: "North", entranceDirection: "North", isVastuCompliant: true },
    brokerId: "broker2"
  },
  {
    id: "prop9", title: "Penthouse with City View in Sadar", type: "flat", price: 15000000,
    location: "Sadar, Nagpur", area: "2500 sq ft",
    description: "Stunning penthouse with panoramic city views. Private terrace.",
    imageUrls: ["https://images.unsplash.com/photo-1600607687939-ce8a6c25118c?w=800"],
    vastu: { facingDirection: "West", entranceDirection: "South-West", isVastuCompliant: true },
    brokerId: "broker4"
  },
  {
    id: "prop10", title: "Row House in Godhni", type: "house", price: 8500000,
    location: "Godhni, Nagpur", area: "1800 sq ft",
    description: "Beautiful row house in gated community. 3 floors, private parking.",
    imageUrls: ["https://images.unsplash.com/photo-1600596542815-ffad4c1539a9?w=800"],
    vastu: { facingDirection: "East", entranceDirection: "North", isVastuCompliant: true },
    brokerId: "broker5"
  },
  {
    id: "prop11", title: "Studio Apartment in Seminary Hills", type: "flat", price: 2500000,
    location: "Seminary Hills, Nagpur", area: "350 sq ft",
    description: "Compact studio apartment perfect for young professionals.",
    imageUrls: ["https://images.unsplash.com/photo-1522708323590-d24dbb6b0267?w=800"],
    vastu: { facingDirection: "North", entranceDirection: "North-East", isVastuCompliant: true },
    brokerId: "broker1"
  },
  {
    id: "prop12", title: "Farm House with Orchard in Khapri", type: "plot", price: 8000000,
    location: "Khapri, Nagpur", area: "3 acres",
    description: "Luxury farm house with fruit orchard. Guest house.",
    imageUrls: ["https://images.unsplash.com/photo-1600585154340-be6161a56a0c?w=800"],
    vastu: { facingDirection: "North", entranceDirection: "North", isVastuCompliant: true },
    brokerId: "broker2"
  },
  {
    id: "prop13", title: "Duplex Apartment in Shantinagar", type: "flat", price: 6500000,
    location: "Shantinagar, Nagpur", area: "1600 sq ft",
    description: "Elegant duplex with 3 bedrooms. Modular kitchen.",
    imageUrls: ["https://images.unsplash.com/photo-1600566753190-17f31ba6753a?w=800"],
    vastu: { facingDirection: "East", entranceDirection: "East", isVastuCompliant: true },
    brokerId: "broker3"
  },
  {
    id: "prop14", title: "Independent Bungalow in Sitabuldi", type: "house", price: 22000000,
    location: "Sitabuldi, Nagpur", area: "3500 sq ft",
    description: "Stunning bungalow in prime location. 5 bedrooms, large compound.",
    imageUrls: ["https://images.unsplash.com/photo-1600585154340-be6161a56a0c?w=800"],
    vastu: { facingDirection: "West", entranceDirection: "West", isVastuCompliant: false },
    brokerId: "broker4"
  },
  {
    id: "prop15", title: "Industrial Plot in Butibori", type: "plot", price: 15000000,
    location: "Butibori MIDC, Nagpur", area: "5000 sq ft",
    description: "Industrial plot in MIDC. Heavy load capacity.",
    imageUrls: ["https://images.unsplash.com/photo-1486406146926-c627a92ad1ab?w=800"],
    vastu: { facingDirection: "North", entranceDirection: "North", isVastuCompliant: true },
    brokerId: "broker5"
  },
  {
    id: "prop16", title: "Garden Flat with Balcony in Hanuman Nagar", type: "flat", price: 3200000,
    location: "Hanuman Nagar, Nagpur", area: "700 sq ft",
    description: "2BHK flat with large balcony. Garden view.",
    imageUrls: ["https://images.unsplash.com/photo-1493809842364-78817add7ffb?w=800"],
    vastu: { facingDirection: "South", entranceDirection: "South-East", isVastuCompliant: true },
    brokerId: "broker1"
  },
  {
    id: "prop17", title: "Heritage Bungalow in Itwari", type: "house", price: 9500000,
    location: "Itwari, Nagpur", area: "2000 sq ft",
    description: "Beautiful heritage style bungalow. 4 bedrooms.",
    imageUrls: ["https://images.unsplash.com/photo-1600585154340-be6161a56a0c?w=800"],
    vastu: { facingDirection: "East", entranceDirection: "East", isVastuCompliant: true },
    brokerId: "broker2"
  },
  {
    id: "prop18", title: "Corner Plot in Pratap Nagar", type: "plot", price: 3800000,
    location: "Pratap Nagar, Nagpur", area: "1800 sq ft",
    description: "Prime corner plot in developed area.",
    imageUrls: ["https://images.unsplash.com/photo-1598228723793-52759bba239c?w=800"],
    vastu: { facingDirection: "North", entranceDirection: "North", isVastuCompliant: true },
    brokerId: "broker3"
  },
  {
    id: "prop19", title: "Luxury Flat in Mahalaxmi Nagar", type: "flat", price: 7500000,
    location: "Mahalaxmi Nagar, Nagpur", area: "1800 sq ft",
    description: "Fully furnished 3BHK. Gym included.",
    imageUrls: ["https://images.unsplash.com/photo-1502672260266-1c1ef2d93688?w=800"],
    vastu: { facingDirection: "North", entranceDirection: "North-East", isVastuCompliant: true },
    brokerId: "broker4"
  },
  {
    id: "prop20", title: "Weekend Home near Ramtek", type: "house", price: 4500000,
    location: "Ramtek, Nagpur", area: "1200 sq ft",
    description: "Cozy weekend home near Ramtek. Peaceful environment.",
    imageUrls: ["https://images.unsplash.com/photo-1600596542815-ffad4c1539a9?w=800"],
    vastu: { facingDirection: "East", entranceDirection: "East", isVastuCompliant: true },
    brokerId: "broker5"
  },
  {
    id: "prop21", title: "Commercial Plot in Hingna MIDC", type: "plot", price: 18000000,
    location: "Hingna MIDC, Nagpur", area: "4000 sq ft",
    description: "Commercial plot near MIDC. High demand.",
    imageUrls: ["https://images.unsplash.com/photo-1486406146926-c627a92ad1ab?w=800"],
    vastu: { facingDirection: "East", entranceDirection: "East", isVastuCompliant: true },
    brokerId: "broker1"
  },
  {
    id: "prop22", title: "1BHK Near Medical College", type: "flat", price: 1500000,
    location: "Medical Square, Nagpur", area: "400 sq ft",
    description: "Affordable 1BHK near Medical College.",
    imageUrls: ["https://images.unsplash.com/photo-1522708323590-d24dbb6b0267?w=800"],
    vastu: { facingDirection: "North", entranceDirection: "North", isVastuCompliant: true },
    brokerId: "broker2"
  },
  {
    id: "prop23", title: "Triplex House in Besa", type: "house", price: 18000000,
    location: "Besa, Nagpur", area: "3200 sq ft",
    description: "Premium triplex with terrace. 5 bedrooms.",
    imageUrls: ["https://images.unsplash.com/photo-1600585154340-be6161a56a0c?w=800"],
    vastu: { facingDirection: "North", entranceDirection: "North", isVastuCompliant: true },
    brokerId: "broker3"
  },
  {
    id: "prop24", title: "School Building Plot in Wadi", type: "plot", price: 8000000,
    location: "Wadi, Nagpur", area: "1 acre",
    description: "Commercial plot perfect for school.",
    imageUrls: ["https://images.unsplash.com/photo-1598228723793-52759bba239c?w=800"],
    vastu: { facingDirection: "East", entranceDirection: "East", isVastuCompliant: true },
    brokerId: "broker4"
  },
  {
    id: "prop25", title: "Semi Furnished 2BHK in Padole Nagar", type: "flat", price: 3200000,
    location: "Padole Nagar, Nagpur", area: "850 sq ft",
    description: "Semi furnished flat. Modular kitchen.",
    imageUrls: ["https://images.unsplash.com/photo-1493809842364-78817add7ffb?w=800"],
    vastu: { facingDirection: "West", entranceDirection: "South-West", isVastuCompliant: false },
    brokerId: "broker5"
  },
  {
    id: "prop26", title: "Luxury Villa with Garden in Nehru Nagar", type: "house", price: 25000000,
    location: "Nehru Nagar, Nagpur", area: "4000 sq ft",
    description: "Ultra luxury villa with private garden.",
    imageUrls: ["https://images.unsplash.com/photo-1613490493576-7fde63acd811?w=800"],
    vastu: { facingDirection: "East", entranceDirection: "North", isVastuCompliant: true },
    brokerId: "broker1"
  },
  {
    id: "prop27", title: "PG Building in Seminary Hills", type: "plot", price: 9000000,
    location: "Seminary Hills, Nagpur", area: "2000 sq ft",
    description: "Ideal for PG/accommodation business.",
    imageUrls: ["https://images.unsplash.com/photo-1486406146926-c627a92ad1ab?w=800"],
    vastu: { facingDirection: "North", entranceDirection: "North", isVastuCompliant: true },
    brokerId: "broker2"
  },
  {
    id: "prop28", title: "Ready to Move 3BHK in Wardha Road", type: "flat", price: 5500000,
    location: "Wardha Road, Nagpur", area: "1200 sq ft",
    description: "Ready to move 3BHK. New construction.",
    imageUrls: ["https://images.unsplash.com/photo-1502672260266-1c1ef2d93688?w=800"],
    vastu: { facingDirection: "East", entranceDirection: "North", isVastuCompliant: true },
    brokerId: "broker3"
  },
  {
    id: "prop29", title: "Affordable Plot in Koradi", type: "plot", price: 1200000,
    location: "Koradi, Nagpur", area: "1000 sq ft",
    description: "Very affordable plot in developing area.",
    imageUrls: ["https://images.unsplash.com/photo-1598228723793-52759bba239c?w=800"],
    vastu: { facingDirection: "North", entranceDirection: "North", isVastuCompliant: true },
    brokerId: "broker4"
  },
  {
    id: "prop30", title: "Co-op Housing Society Flat in MIDC", type: "flat", price: 2800000,
    location: "MIDC, Nagpur", area: "650 sq ft",
    description: "1BHK in cooperative housing society.",
    imageUrls: ["https://images.unsplash.com/photo-1493809842364-78817add7ffb?w=800"],
    vastu: { facingDirection: "West", entranceDirection: "South-West", isVastuCompliant: false },
    brokerId: "broker5"
  },
  {
    id: "prop31", title: "Farm Land in Kalameshwar", type: "plot", price: 4500000,
    location: "Kalameshwar, Nagpur", area: "5 acres",
    description: "Agricultural land for farming. Water bore.",
    imageUrls: ["https://images.unsplash.com/photo-1500382017468-9049fed747ef?w=800"],
    vastu: { facingDirection: "East", entranceDirection: "East", isVastuCompliant: true },
    brokerId: "broker1"
  },
  {
    id: "prop32", title: "Furnished 2BHK in Shankar Nagar", type: "flat", price: 4800000,
    location: "Shankar Nagar, Nagpur", area: "950 sq ft",
    description: "Fully furnished 2BHK. AC, TV included.",
    imageUrls: ["https://images.unsplash.com/photo-1522708323590-d24dbb6b0267?w=800"],
    vastu: { facingDirection: "North", entranceDirection: "North-East", isVastuCompliant: true },
    brokerId: "broker2"
  },
  {
    id: "prop33", title: "Commercial Shop Space in Cotton Market", type: "plot", price: 15000000,
    location: "Cotton Market, Nagpur", area: "800 sq ft",
    description: "Premium retail shop in main market.",
    imageUrls: ["https://images.unsplash.com/photo-1486406146926-c627a92ad1ab?w=800"],
    vastu: { facingDirection: "East", entranceDirection: "East", isVastuCompliant: true },
    brokerId: "broker3"
  },
  {
    id: "prop34", title: "Junior 2BHK in Nandanvan", type: "flat", price: 2200000,
    location: "Nandanvan, Nagpur", area: "600 sq ft",
    description: "Affordable 2BHK for first time buyers.",
    imageUrls: ["https://images.unsplash.com/photo-1493809842364-78817add7ffb?w=800"],
    vastu: { facingDirection: "North", entranceDirection: "North", isVastuCompliant: true },
    brokerId: "broker4"
  },
  {
    id: "prop35", title: "Luxury Bungalow in Ajni Square", type: "house", price: 32000000,
    location: "Ajni Square, Nagpur", area: "5000 sq ft",
    description: "Grand bungalow in prime location. 6 bedrooms.",
    imageUrls: ["https://images.unsplash.com/photo-1600585154340-be6161a56a0c?w=800"],
    vastu: { facingDirection: "East", entranceDirection: "East", isVastuCompliant: true },
    brokerId: "broker5"
  },
  {
    id: "prop36", title: "Infotech Park Flat in Mihan", type: "flat", price: 4500000,
    location: "Mihan SEZ, Nagpur", area: "800 sq ft",
    description: "2BHK near IT SEZ. Good for rental.",
    imageUrls: ["https://images.unsplash.com/photo-1502672260266-1c1ef2d93688?w=800"],
    vastu: { facingDirection: "East", entranceDirection: "East", isVastuCompliant: true },
    brokerId: "broker1"
  },
  {
    id: "prop37", title: "Farm Land Investment in Gumthala", type: "plot", price: 2000000,
    location: "Gumthala, Nagpur", area: "4 acres",
    description: "Agricultural land for investment.",
    imageUrls: ["https://images.unsplash.com/photo-1500382017468-9049fed747ef?w=800"],
    vastu: { facingDirection: "North", entranceDirection: "North", isVastuCompliant: true },
    brokerId: "broker2"
  },
  {
    id: "prop38", title: "Penthouse Suite in Dhantoli", type: "flat", price: 12000000,
    location: "Dhantoli, Nagpur", area: "2200 sq ft",
    description: "Luxury penthouse with 4 bedrooms.",
    imageUrls: ["https://images.unsplash.com/photo-1600607687939-ce8a6c25118c?w=800"],
    vastu: { facingDirection: "South", entranceDirection: "South-West", isVastuCompliant: true },
    brokerId: "broker3"
  },
  {
    id: "prop39", title: "Old House for Renovation in Gandhibagh", type: "house", price: 2500000,
    location: "Gandhibagh, Nagpur", area: "1000 sq ft",
    description: "Old house in prime location. Rebuild potential.",
    imageUrls: ["https://images.unsplash.com/photo-1600585154340-be6161a56a0c?w=800"],
    vastu: { facingDirection: "West", entranceDirection: "South", isVastuCompliant: false },
    brokerId: "broker4"
  },
  {
    id: "prop40", title: "Retail Showroom Space in CA Road", type: "plot", price: 20000000,
    location: "CA Road, Nagpur", area: "1200 sq ft",
    description: "Premium retail showroom. High footfall area.",
    imageUrls: ["https://images.unsplash.com/photo-1486406146926-c627a92ad1ab?w=800"],
    vastu: { facingDirection: "East", entranceDirection: "East", isVastuCompliant: true },
    brokerId: "broker5"
  }
];

// For testing - just copy these to Firestore Console manually
console.log("Brokers:", JSON.stringify(brokers, null, 2));
console.log("\nProperties:", JSON.stringify(properties.length, "items"));
