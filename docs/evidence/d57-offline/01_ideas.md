# Chupi's ideas: the draft for review (D57, D58)

`app/src/main/assets/finder/ideas.json` holds what offline Plan my trip lays out with no network (`GuidePlanner`): 869 sights and 1007 meal picks for the guide's 60 places, each place split into areas (neighborhoods, or a day trip's town).

- **A day:** breakfast, a morning sight, lunch, an afternoon sight and dinner; Day 1 starts with check-in (after the landing for a trip with a flight), and the last day ends with check-out before the flight home.
- **Meals follow the day's sights:** lunch and dinner come from the area of that day's sights when a pick is there, else from the picks that work anywhere, else a plain line ("A bite in Belém").
- **A day trip** takes a full day: breakfast, the trip, a meal in its town, dinner back in the city.
- **Seasonal** ideas and picks (months given) only show on days in those months.

They're Claude's draft from general travel knowledge, for your review. The rules the app checks (`IdeasCodec`, `BundledIdeasTest`) and this page come from `tools/finder_ideas/build_ideas.py`. A meal's title never names the meal: the card already says Breakfast, Lunch or Dinner.

## ⚑ Check these first

- **Tijuana:** Craft beer tasting in Plaza Fiesta. The bars there change often.
- **Tijuana:** Food trucks at Telefónica Gastro Park. Food parks open and close; check it's still there, and that Zona Río fits.
- **Dubai:** Museum of the Future. It's by Emirates Towers on Sheikh Zayed Road, about 2 km from Downtown; check the area fits.
- **Dubai:** Grilled fish by the Deira fish market. The fish market moved to the Waterfront Market in 2017; check its restaurants.
- **Tokyo:** The tuna auction from Toyosu Market's gallery. The viewing gallery's rules change; check it's still open to visitors.
- **Tokyo:** teamLab's digital art museum. TeamLab Planets is in Toyosu and Borderless is in Azabudai Hills; check which one.
- **Kuala Lumpur:** KL Forest Eco Park's canopy walk. The canopy walk has closed for repairs before.
- **Kuala Lumpur:** Thean Hou Temple's lanterns. The temple is on Robson Heights, south of Brickfields; check the area's name.
- **Istanbul:** A whirling dervish ceremony in Sirkeci. Check the ceremonies still run at the cultural center in Sirkeci.
- **Chicago:** Architecture river cruise. Cruises run about April to November; check the months.
- **Chicago:** Buckingham Fountain's evening light show. The fountain runs about May to mid-October; check the months.
- **Beijing:** Wangfujing's night food street. The old Donghuamen night market closed in 2016; check the snack street is still open.
- **Beijing:** Spicy crayfish on Gui Jie. Gui Jie is about 1 km south of the Lama Temple; check the area fits.
- **Delhi:** Day trip to Agra's Taj Mahal. A long day: 3 to 4 hours each way by road or train; the Taj closes on Fridays.
- **Denver:** The Denver Mint's coin tour. Tours need booking and pause at times; check they're running.
- **Denver:** Food trucks in Civic Center Park. The summer food-truck days' months are a guess.
- **Guangzhou:** Canton Tower views. The tower stands just across the river in Haizhu; check the area fits.
- **Madrid:** Wine bars around Plaza de Santa Ana. The square sits between Sol and the Prado; check the area fits.
- **Seoul:** DMZ tour, booked ahead. Tours are sometimes suspended; check they're running.
- **Shenzhen:** Sea World Shekou at night. May be too obscure for visitors.
- **Los Cabos:** Art Walk in San José del Cabo. Runs on Thursdays, roughly November to June.
- **Honolulu:** Snorkel Hanauma Bay. Closed on Mondays and Tuesdays.
- **Phuket:** Phuket Weekend Night Market. Only on weekends; the plan may put it on a weekday.
- **Sydney:** New Year's Eve fireworks on the harbour. Only on December 31.
- **Barcelona:** Sunset from the Bunkers del Carmel. Just outside Gràcia, in El Carmel.
- **Barcelona:** The Magic Fountain of Montjuïc. Shows run only some evenings; it was off in the 2023-24 drought.
- **Lisbon:** Santo António festival in the streets. The big night is June 12.
- **Reykjavík:** Blue Lagoon soak. Volcanic eruptions nearby have closed it at times.
- **Queenstown:** Day trip to Milford Sound. A long day: about 4 hours each way by road.
- **Queenstown:** Lake cruise on the TSS Earnslaw. The steamer has had long refits; check it's sailing.
- **Cusco:** Day trip to Machu Picchu. A very long day: about 3.5 hours by train each way.
- **San José:** Day trip to Poás Volcano. Eruptions have closed the park at times.
- **San José:** Costa Rican Art Museum in La Sabana park. It has closed for repairs before; check it's open.
- **Nairobi:** Masai Mara for the Great Migration. A long drive or a flight, more than a day trip; fly-in day safaris exist.
- **Nairobi:** Maasai Market. It moves to a different spot each day of the week.
- **Salt Lake City:** Mole at Red Iguana. It's just west of downtown, on North Temple.
- **Sapporo:** Skiing at Sapporo Teine. Niseko dropped: two hours or more away, too far for an afternoon.
- **Sapporo:** Omu curry, Furano's omelet curry. A local dish since the 2000s; check it's still served.
- **Lake Tahoe:** Vikingsholm and the Emerald Bay trail. House tours run only in summer, and snow can close Highway 89.
- **Lake Tahoe:** Thunderbird Lodge tour. Tours run only part of the year; the months are a guess.
- **Mexico City:** Diego Rivera's murals at the Palacio Nacional. Access to the murals has been on and off.
- **Mexico City:** Lucha libre at Arena México. It's in Doctores, next to Roma Norte.
- **Lima:** Pachamanca at a country restaurant near Pachacamac. Country restaurants there are busiest at weekends; check they open midweek.
- **Bangkok:** Muay Thai fight night. Rajadamnern Stadium is just east of the old city.
- **Athens:** Panathenaic Stadium. It's in Pangrati, across the road from the National Garden.
- **Cairo:** Tanoura dancers at the Wikala of al-Ghuri. Check the troupe still performs there, and on which nights.
- **Prague:** Letná Park's beer garden. Months added: it closes in winter.
- **Vienna:** Pork knuckle and Budvar at the Prater's Schweizerhaus. Open about March to October; check the months.
- **Marrakech:** Bahia Palace. It's between the Kasbah and the Mellah.
- **Toronto:** A Raptors or Leafs game. Months added: no regular-season home games in summer.

## Seattle (14 sights, 18 meals)

**Areas:** Downtown, Pioneer Square, Queen Anne, Capitol Hill, Lake Union, Ballard, Magnolia, Bainbridge Island

| Time | Sight | Note | Area | Style | Months | Changed |
| --- | --- | --- | --- | --- | --- | --- |
| Early morning | Sunrise over Elliott Bay from Kerry Park | Mount Rainier on a clear day | Queen Anne | cities |  |  |
| Morning | Pike Place Market as the stalls open | Fish, flowers and first coffee | Downtown | food |  |  |
| Morning | Ferry across Puget Sound to Bainbridge Island | Skyline views on the way back | Bainbridge Island | nature |  |  |
| Late morning | Chihuly Garden and Glass at Seattle Center |  | Queen Anne | cities |  |  |
| Late morning | Discovery Park loop to the lighthouse |  | Magnolia | nature |  |  |
| Midday | Space Needle's glass floor and views |  | Queen Anne | cities |  |  |
| Afternoon | Museum of Pop Culture beside the Needle |  | Queen Anne | cities |  |  |
| Afternoon | Ballard Locks and the fish ladder | Salmon run July to September | Ballard | nature |  |  |
| Afternoon | Underground Tour of old Pioneer Square | The city buried in 1889 | Pioneer Square | history |  |  |
| Afternoon | Volunteer Park and its conservatory | City views from the water tower | Capitol Hill | nature |  | new |
| Afternoon | Kayak Lake Union past the houseboats |  | Lake Union | nature | Jun, Jul, Aug, Sep |  |
| Evening | Sunset at Gas Works Park | Skyline across Lake Union | Lake Union | cities |  |  |
| Evening | The Seattle Great Wheel at dusk | On the waterfront at Pier 57 | Downtown | cities |  | new |
| Night | Bars and live music along Pike and Pine streets |  | Capitol Hill | cities |  | new |

| Meal | Pick | Note | Area | Months | Changed |
| --- | --- | --- | --- | --- | --- |
| Breakfast | Dutch baby pancakes at a neighborhood diner | A Seattle invention | Anywhere |  | new |
| Breakfast | A latte and a pastry at a local roaster |  | Anywhere |  | new |
| Breakfast | Smoked salmon on a bagel | Northwest lox, cured or smoked | Anywhere |  | new |
| Breakfast | Piroshky from a Pike Place bakery | Beef and cheese is the classic | Downtown |  | new |
| Breakfast | Scandinavian pastries in Ballard | Cardamom buns | Ballard |  | new |
| Lunch | Teriyaki at a neighborhood shop | Seattle's own, chicken over rice | Anywhere |  | new |
| Lunch | A bowl of pho at a family-run shop |  | Anywhere |  | new |
| Lunch | Poke bowls from a seafood counter |  | Anywhere |  | new |
| Lunch | Clam chowder at Pike Place Market | Try it in a bread bowl | Downtown |  | new |
| Lunch | Fish and chips on the waterfront piers | Eat outside with the gulls | Downtown |  | reworded from "Seafood lunch on the waterfront piers" |
| Lunch | Food stalls in the Seattle Center Armory | Steps from the Space Needle | Queen Anne |  | new |
| Lunch | Cafés along Winslow Way | A short walk from the ferry | Bainbridge Island |  | new |
| Dinner | Craft beer and small plates in Capitol Hill |  | Capitol Hill |  | reworded from "Dinner and craft beer in Capitol Hill" |
| Dinner | Cedar-plank salmon at a Northwest restaurant | Ask for wild salmon | Anywhere |  | new |
| Dinner | Dungeness crab at a seafood house | Order it whole, with butter | Anywhere |  | new |
| Dinner | Sushi with Pacific Northwest fish |  | Anywhere |  | new |
| Dinner | Oysters on the half shell in Ballard | Washington oysters | Ballard |  | new |
| Dinner | Pubs and bistros in Lower Queen Anne | Near the Space Needle | Queen Anne |  | new |

## Tijuana (13 sights, 18 meals)

**Areas:** Zona Centro, Zona Río, Playas de Tijuana, Valle de Guadalupe, Rosarito

| Time | Sight | Note | Area | Style | Months | Changed |
| --- | --- | --- | --- | --- | --- | --- |
| Morning | Mercado Hidalgo's chilies, candy and fruit |  | Zona Río | food |  |  |
| Morning | Day trip to Valle de Guadalupe's wineries (day trip) | About 90 minutes south | Valle de Guadalupe | food |  |  |
| Morning | Day trip to Rosarito Beach (day trip) | Puerto Nuevo's lobster just south | Rosarito | beaches |  | new |
| Late morning | Centro Cultural Tijuana and its dome theater |  | Zona Río | cities |  |  |
| Late morning | The Tijuana Arch and the old downtown |  | Zona Centro | history |  |  |
| Late morning | The cathedral of Our Lady of Guadalupe |  | Zona Centro | history |  | new |
| Midday | Mercado de Artesanías' crafts and pottery | Near the border crossing | Zona Centro | cities |  | new |
| Afternoon | Playas de Tijuana and the border fence by the sea |  | Playas de Tijuana | beaches |  |  |
| Afternoon | Pasaje Rodríguez's murals and small galleries |  | Zona Centro | cities |  |  |
| Afternoon | ⚑ Craft beer tasting in Plaza Fiesta |  | Zona Río | food |  |  |
| Evening | Sunset on the Playas boardwalk |  | Playas de Tijuana | beaches |  |  |
| Evening | Mariachis in Plaza Santa Cecilia |  | Zona Centro | cities |  | new |
| Night | Live music and mezcal along Sexta Street |  | Zona Centro | cities |  |  |

| Meal | Pick | Note | Area | Months | Changed |
| --- | --- | --- | --- | --- | --- |
| Breakfast | Chilaquiles at a fonda | Red or green salsa | Anywhere |  | new |
| Breakfast | Tamales and atole from a street cart | Early, before they sell out | Anywhere |  | new |
| Breakfast | Café de olla and pan dulce at a panadería | Conchas are the classic | Anywhere |  | new |
| Breakfast | Machaca with eggs and flour tortillas | A northern Mexico classic | Anywhere |  | new |
| Breakfast | Birria tacos on Avenida Revolución | Dip them in the consommé | Zona Centro |  | reworded from "Breakfast tacos on Avenida Revolución" |
| Lunch | Tacos de adobada at a street stand | Tijuana's al pastor | Anywhere |  | new |
| Lunch | Fish tacos from a Baja stand | Battered, with cabbage and crema | Anywhere |  | new |
| Lunch | Seafood cocteles at a marisquería | Shrimp or octopus | Anywhere |  | new |
| Lunch | Tortas from a lonchería near the Arch |  | Zona Centro |  | new |
| Lunch | ⚑ Food trucks at Telefónica Gastro Park |  | Zona Río |  | reworded from "Lunch at Telefónica Gastro Park's food trucks" |
| Lunch | Lobster Puerto Nuevo style | Fried, with beans and flour tortillas | Rosarito |  | new |
| Lunch | Tasting menus at a Valle de Guadalupe winery | Book ahead on weekends | Valle de Guadalupe |  | new |
| Dinner | Caesar salad where it was born, at Caesar's | Tossed at the table | Zona Centro |  |  |
| Dinner | Carne asada tacos at a taquería | Grilled over mesquite | Anywhere |  | new |
| Dinner | Pozole at a cenaduría | Red pozole with all the toppings | Anywhere |  | new |
| Dinner | Enchiladas and mole at a family fonda |  | Anywhere |  | new |
| Dinner | Baja Med cooking in Zona Río | Tijuana's own cuisine | Zona Río |  | new |
| Dinner | Grilled fish on the Playas boardwalk |  | Playas de Tijuana |  | new |

## Los Angeles (13 sights, 18 meals)

**Areas:** Downtown, Hollywood, West Hollywood, Fairfax, Koreatown, Santa Monica, Malibu, Brentwood, Burbank

| Time | Sight | Note | Area | Style | Months | Changed |
| --- | --- | --- | --- | --- | --- | --- |
| Early morning | Griffith Park trail at sunrise | Hollywood Sign views | Hollywood | nature |  |  |
| Morning | Bike the beach path from Santa Monica to Venice |  | Santa Monica | beaches |  |  |
| Late morning | The Getty Center's gardens and galleries | Views over the city | Brentwood | cities |  |  |
| Late morning | Walk of Fame and the TCL Chinese Theatre |  | Hollywood | cities |  |  |
| Late morning | LACMA's Urban Light and the La Brea Tar Pits | Side by side on Wilshire | Fairfax | cities |  | new |
| Midday | Olvera Street and old El Pueblo | Where the city began in 1781 | Downtown | history |  | new |
| Afternoon | Walt Disney Concert Hall and The Broad |  | Downtown | cities |  |  |
| Afternoon | Sun and surf at Malibu's Zuma Beach |  | Malibu | beaches |  |  |
| Afternoon | Studio tour in Burbank or Universal City |  | Burbank | cities |  |  |
| Evening | Sunset at the Santa Monica Pier |  | Santa Monica | beaches |  |  |
| Night | Griffith Observatory's telescopes after dark |  | Hollywood | nature |  |  |
| Night | Jazz or comedy on the Sunset Strip |  | West Hollywood | cities |  |  |
| Night | Karaoke and late bars in Koreatown |  | Koreatown | cities |  | new |

| Meal | Pick | Note | Area | Months | Changed |
| --- | --- | --- | --- | --- | --- |
| Breakfast | Egg-and-chorizo burritos from a taco truck |  | Anywhere |  | new |
| Breakfast | Pancakes at a classic Googie coffee shop | Space-age diners from the 1950s | Anywhere |  | new |
| Breakfast | Avocado toast at a sidewalk café |  | Anywhere |  | new |
| Breakfast | Coffee and donuts at the Original Farmers Market | Open-air stalls since 1934 | Fairfax |  | reworded from "Breakfast at the Original Farmers Market" |
| Lunch | Tacos from a street truck | Al pastor or carne asada | Anywhere |  | new |
| Lunch | Korean tacos from a food truck | LA's own fusion | Anywhere |  | new |
| Lunch | Sushi at a strip-mall counter | The best spots hide in plain sight | Anywhere |  | new |
| Lunch | Taco stalls at Grand Central Market | A downtown food hall since 1917 | Downtown |  | reworded from "Tacos at Grand Central Market downtown" |
| Lunch | French dip sandwiches downtown | LA claims the invention | Downtown |  | new |
| Lunch | Thai food in Thai Town | In East Hollywood | Hollywood |  | new |
| Lunch | Seafood at a Malibu beach shack |  | Malibu |  | new |
| Dinner | Mariscos and aguachile at a Mexican seafood spot |  | Anywhere |  | new |
| Dinner | Burgers and fries at a drive-in stand |  | Anywhere |  | new |
| Dinner | Plant-based bowls at a vegan spot |  | Anywhere |  | new |
| Dinner | Korean barbecue in Koreatown | Go with a group | Koreatown |  |  |
| Dinner | Ramen in Little Tokyo |  | Downtown |  | new |
| Dinner | Seafood by the beach in Santa Monica |  | Santa Monica |  | new |
| Dinner | Martinis and steaks at an old Hollywood grill | Musso & Frank, open since 1919 | Hollywood |  | new |

## Paris (15 sights, 18 meals)

**Areas:** Louvre, Île de la Cité, Le Marais, Saint-Germain, Eiffel Tower, Champs-Élysées, Montmartre, Canal Saint-Martin, Versailles

| Time | Sight | Note | Area | Style | Months | Changed |
| --- | --- | --- | --- | --- | --- | --- |
| Early morning | Montmartre's quiet streets before the crowds | Sacré-Cœur at first light | Montmartre | history |  |  |
| Morning | The Louvre as it opens | Start with the Denon wing | Louvre | history |  |  |
| Morning | Day trip to Versailles' palace and gardens (day trip) | Go early | Versailles | history |  |  |
| Late morning | Sainte-Chapelle's stained glass |  | Île de la Cité | history |  |  |
| Late morning | Musée d'Orsay's Impressionists |  | Saint-Germain | cities |  |  |
| Late morning | Monet's Water Lilies at the Orangerie | In the Tuileries Garden | Louvre | cities |  | new |
| Midday | Notre-Dame Cathedral, restored and reopened |  | Île de la Cité | history |  | new |
| Midday | The Tuileries Garden to Place de la Concorde |  | Louvre | cities |  | new |
| Afternoon | Walk the Seine from Notre-Dame to the Eiffel Tower |  | Eiffel Tower | cities |  |  |
| Afternoon | Le Marais, falafel and the Place des Vosges |  | Le Marais | cities |  |  |
| Afternoon | Arc de Triomphe and the Champs-Élysées | Climb the arch for the view | Champs-Élysées | history |  | new |
| Evening | Seine river cruise at dusk |  | Eiffel Tower | cities |  |  |
| Evening | The Eiffel Tower lit up from the Trocadéro |  | Eiffel Tower | cities |  |  |
| Night | Wine bar by the Canal Saint-Martin |  | Canal Saint-Martin | food |  |  |
| Night | A cabaret show at the Moulin Rouge | Book ahead | Montmartre | cities |  | new |

| Meal | Pick | Note | Area | Months | Changed |
| --- | --- | --- | --- | --- | --- |
| Breakfast | Croissants and coffee at a corner bakery |  | Anywhere |  |  |
| Breakfast | A tartine and café crème at a zinc-bar café | Bread, butter and jam | Anywhere |  | new |
| Breakfast | Crêpes from a street stand | Butter and sugar, or Nutella | Anywhere |  | new |
| Breakfast | Coffee on a Saint-Germain café terrace | Les Deux Magots or Café de Flore | Saint-Germain |  | new |
| Breakfast | Pastries at a Montmartre boulangerie |  | Montmartre |  | new |
| Lunch | A jambon-beurre from a boulangerie | Ham and butter on a baguette | Anywhere |  | new |
| Lunch | Croque monsieur at a neighborhood café |  | Anywhere |  | new |
| Lunch | The plat du jour at a brasserie | The day's set dish | Anywhere |  | new |
| Lunch | Steak frites at a Saint-Germain bistro |  | Saint-Germain |  | reworded from "Lunch at a bistro in Saint-Germain" |
| Lunch | Picnic in the Luxembourg Gardens | Cheese and a baguette from nearby shops | Saint-Germain |  |  |
| Lunch | Hot chocolate and pastries at Angelina | On Rue de Rivoli since 1903 | Louvre |  | new |
| Lunch | Cafés and market stalls on Rue Cler | A market street near the tower | Eiffel Tower |  | new |
| Dinner | Duck confit at a classic bistro |  | Anywhere |  | new |
| Dinner | Onion soup and oysters at a brasserie |  | Anywhere |  | new |
| Dinner | Boeuf bourguignon at a neighborhood bistro |  | Anywhere |  | new |
| Dinner | Bistros around the Palais-Royal | Under the old arcades | Louvre |  | new |
| Dinner | Wine and small plates in the Marais |  | Le Marais |  | new |
| Dinner | A bistro on Rue Saint-Dominique | A few streets from the tower | Eiffel Tower |  | new |

## London (16 sights, 16 meals)

**Areas:** Westminster, West End, South Bank, Tower Hill, Bloomsbury, Kensington, Camden, Kew

| Time | Sight | Note | Area | Style | Months | Changed |
| --- | --- | --- | --- | --- | --- | --- |
| Early morning | Thames path at sunrise by Tower Bridge |  | Tower Hill | cities |  |  |
| Morning | Tower of London and the Crown Jewels |  | Tower Hill | history |  |  |
| Late morning | British Museum and the Rosetta Stone | Free to enter | Bloomsbury | history |  |  |
| Late morning | Changing of the Guard at Buckingham Palace | Check which days it runs | Westminster | history |  |  |
| Late morning | Natural History Museum and the V&A | Free, side by side | Kensington | history |  | new |
| Midday | Covent Garden's piazza and street performers |  | West End | cities |  | new |
| Afternoon | Westminster Abbey and Big Ben |  | Westminster | history |  |  |
| Afternoon | Tate Modern and the Millennium Bridge |  | South Bank | cities |  |  |
| Afternoon | The National Gallery and Trafalgar Square | Free to enter | Westminster | cities |  | new |
| Afternoon | Camden Market's food and stalls |  | Camden | food |  |  |
| Afternoon | Afternoon tea at Fortnum & Mason | Scones, clotted cream and jam | West End | food |  | new |
| Afternoon | Kew Gardens in spring bloom |  | Kew | nature | Apr, May |  |
| Evening | Sunset from Primrose Hill |  | Camden | nature |  |  |
| Evening | The London Eye at dusk |  | South Bank | cities |  | new |
| Evening | A West End show |  | West End | cities |  |  |
| Night | Jazz in a Soho club | Ronnie Scott's, open since 1959 | West End | cities |  | new |

| Meal | Pick | Note | Area | Months | Changed |
| --- | --- | --- | --- | --- | --- |
| Breakfast | A full English at a neighborhood café | Eggs, bacon, beans and toast | Anywhere |  | new |
| Breakfast | A bacon butty and a mug of tea |  | Anywhere |  | new |
| Breakfast | A flat white and a pastry at an independent café |  | Anywhere |  | new |
| Breakfast | Coffee and pastries at Borough Market |  | South Bank |  | reworded from "Breakfast at Borough Market" |
| Lunch | Fish and chips from a chippy | Salt and malt vinegar | Anywhere |  | new |
| Lunch | A ploughman's plate at a pub | Cheese, pickle and crusty bread | Anywhere |  | new |
| Lunch | Street food from a market stall |  | Anywhere |  | new |
| Lunch | A pint and a sandwich at a Whitehall pub |  | Westminster |  | new |
| Lunch | Dim sum in Chinatown | Off Leicester Square | West End |  | new |
| Lunch | A picnic in Hyde Park | Pick up food from a nearby deli | Kensington |  | reworded from "Picnic in Hyde Park or Regent's Park" |
| Dinner | Curry at a curry house | Chicken tikka masala, a London classic | Anywhere |  | new |
| Dinner | A roast at a traditional pub | Sundays, with Yorkshire pudding | Anywhere |  | new |
| Dinner | Modern British cooking at a gastropub |  | Anywhere |  | new |
| Dinner | Steak and ale pie in a Covent Garden pub |  | West End |  | reworded from "Pub supper in Covent Garden" |
| Dinner | Pre-theatre set menus in Soho | Eat early before a show | West End |  | new |
| Dinner | Riverside restaurants on the South Bank | Views of St Paul's across the river | South Bank |  | new |

## Dubai (13 sights, 18 meals)

**Areas:** Downtown Dubai, Jumeirah, Deira, Bur Dubai, Dubai Marina, Dubai Desert, Abu Dhabi

| Time | Sight | Note | Area | Style | Months | Changed |
| --- | --- | --- | --- | --- | --- | --- |
| Early morning | Sunrise drive to the desert dunes |  | Dubai Desert | nature |  |  |
| Morning | Abra boat across Dubai Creek to the old souks |  | Deira | history |  |  |
| Morning | Gold and spice souks in Deira |  | Deira | cities |  |  |
| Morning | Day trip to Abu Dhabi's Sheikh Zayed Grand Mosque (day trip) | About 90 minutes by road | Abu Dhabi | history |  | new |
| Late morning | Al Fahidi's wind towers and old lanes |  | Bur Dubai | history |  |  |
| Late morning | Jumeirah Mosque and Jumeirah Beach |  | Jumeirah | history |  |  |
| Midday | The Dubai Frame's views of old and new Dubai |  | Bur Dubai | cities |  | new |
| Afternoon | Burj Khalifa's observation decks | Book a slot near sunset | Downtown Dubai | cities |  |  |
| Afternoon | ⚑ Museum of the Future |  | Downtown Dubai | cities |  |  |
| Afternoon | Kite Beach swim with Burj Al Arab views |  | Jumeirah | beaches |  |  |
| Evening | Dubai Fountain show below the Burj Khalifa |  | Downtown Dubai | cities |  |  |
| Night | Dubai Marina's waterfront walk at night |  | Dubai Marina | cities |  | reworded from "Dubai Marina walk and dinner" |
| Night | Souk Madinat Jumeirah by night |  | Jumeirah | cities |  |  |

| Meal | Pick | Note | Area | Months | Changed |
| --- | --- | --- | --- | --- | --- |
| Breakfast | Manakish from a Lebanese bakery | Za'atar or cheese | Anywhere |  | new |
| Breakfast | Karak chai and paratha at a cafeteria |  | Anywhere |  | new |
| Breakfast | Ful medames and falafel at a Levantine café |  | Anywhere |  | new |
| Breakfast | Emirati dishes at a café in Al Fahidi | Try balaleet and chebab | Bur Dubai |  | new |
| Breakfast | Beachfront cafés in Jumeirah |  | Jumeirah |  | new |
| Lunch | Shawarma from a street-side stand |  | Anywhere |  | new |
| Lunch | Chicken mandi at a Yemeni restaurant | Rice cooked under the meat | Anywhere |  | new |
| Lunch | Biryani at an Indian or Pakistani restaurant |  | Anywhere |  | new |
| Lunch | Food courts and cafés in the Dubai Mall | With views of the fountain | Downtown Dubai |  | reworded from "Lunch in the Dubai Mall" |
| Lunch | ⚑ Grilled fish by the Deira fish market |  | Deira |  | new |
| Lunch | Food trucks and juice bars at Kite Beach |  | Jumeirah |  | new |
| Dinner | Lebanese mezze and grills |  | Anywhere |  | new |
| Dinner | Persian kebabs and saffron rice |  | Anywhere |  | new |
| Dinner | An Indian thali at a vegetarian restaurant |  | Anywhere |  | new |
| Dinner | Restaurants facing the Dubai Fountain | Book a terrace table | Downtown Dubai |  | new |
| Dinner | Souk Madinat's canal-side restaurants |  | Jumeirah |  | new |
| Dinner | Waterfront restaurants on the Marina Walk |  | Dubai Marina |  | new |
| Dinner | A desert camp feast under the stars | Barbecue after a sunset dune drive | Dubai Desert |  | reworded from "Desert camp dinner under the stars" |

## Tokyo (15 sights, 18 meals)

**Areas:** Asakusa, Ueno, Akihabara, Ginza, Shinjuku, Shibuya, Toyosu, Komagome, Kamakura

| Time | Sight | Note | Area | Style | Months | Changed |
| --- | --- | --- | --- | --- | --- | --- |
| Early morning | Sunrise at Senso-ji, then Nakamise street | Before the crowds | Asakusa | history |  |  |
| Early morning | ⚑ The tuna auction from Toyosu Market's gallery | Go very early | Toyosu | food |  | new |
| Morning | Meiji Shrine's forest paths |  | Shibuya | history |  |  |
| Late morning | Day trip to Kamakura's Great Buddha (day trip) | An hour by train | Kamakura | history |  |  |
| Late morning | ⚑ teamLab's digital art museum |  | Toyosu | cities |  |  |
| Late morning | Ueno Park and the Tokyo National Museum |  | Ueno | history |  | new |
| Midday | Hanami picnic in Shinjuku Gyoen |  | Shinjuku | nature | Mar, Apr |  |
| Afternoon | Harajuku's Takeshita Street and Omotesando |  | Shibuya | cities |  |  |
| Afternoon | Yanaka's old temples and alleys | A short walk from Ueno Park | Ueno | history |  |  |
| Afternoon | Akihabara's arcades and electronics |  | Akihabara | cities |  |  |
| Afternoon | Kabuki at the Kabuki-za | Single-act tickets are sold on the day | Ginza | history |  | new |
| Afternoon | Autumn leaves in Rikugien Garden |  | Komagome | nature | Nov, Dec |  |
| Evening | Shibuya Crossing at night from above |  | Shibuya | cities |  |  |
| Night | Night views from Tokyo Skytree | Across the river from Asakusa | Asakusa | cities |  | reworded from "Night views from Tokyo Skytree or Shibuya Sky" |
| Night | Golden Gai's tiny bars |  | Shinjuku | cities |  | new |

| Meal | Pick | Note | Area | Months | Changed |
| --- | --- | --- | --- | --- | --- |
| Breakfast | Onigiri and coffee from a konbini | Convenience stores do it well | Anywhere |  | new |
| Breakfast | A Japanese set at a teishoku shop | Grilled fish, rice and miso soup | Anywhere |  | new |
| Breakfast | Thick toast and coffee at a kissaten | An old-style coffee house | Anywhere |  | new |
| Breakfast | Sushi and tamagoyaki at Tsukiji Outer Market | Go early | Ginza |  | reworded from "Breakfast at Tsukiji Outer Market" |
| Breakfast | Melon pan from a stand in Asakusa |  | Asakusa |  | new |
| Lunch | Soba at a standing noodle counter |  | Anywhere |  | new |
| Lunch | Tonkatsu at a counter restaurant | Breaded pork cutlet | Anywhere |  | new |
| Lunch | Sushi at a conveyor-belt shop |  | Anywhere |  | new |
| Lunch | Ramen in a Shinjuku side street |  | Shinjuku |  | reworded from "Ramen lunch in a Shinjuku side street" |
| Lunch | Tempura rice bowls in Asakusa |  | Asakusa |  | new |
| Lunch | Bento from a Shibuya department store food hall | In the basement floors | Shibuya |  | new |
| Dinner | Sushi at a neighborhood counter | Ask for omakase | Anywhere |  | new |
| Dinner | Izakaya plates and highballs | Small plates to share | Anywhere |  | new |
| Dinner | Okonomiyaki or monjayaki you grill yourself | Monja is Tokyo's own | Anywhere |  | new |
| Dinner | Yakitori and beer under the Yurakucho tracks |  | Ginza |  | reworded from "Izakaya dinner under the Yurakucho tracks" |
| Dinner | Shabu-shabu in Shinjuku | Thin beef swished in hot broth | Shinjuku |  | new |
| Dinner | Sukiyaki in Asakusa | An old Tokyo favorite | Asakusa |  | new |
| Dinner | Wagyu yakiniku in Shibuya | Grilled at your table | Shibuya |  | new |

## Kuala Lumpur (14 sights, 18 meals)

**Areas:** KLCC, Bukit Bintang, Bukit Nanas, Chinatown, Merdeka Square, Lake Gardens, Kampung Baru, Robson Heights, Batu Caves

| Time | Sight | Note | Area | Style | Months | Changed |
| --- | --- | --- | --- | --- | --- | --- |
| Early morning | Batu Caves before the heat | 272 rainbow steps | Batu Caves | history |  |  |
| Morning | ⚑ KL Forest Eco Park's canopy walk |  | Bukit Nanas | nature |  |  |
| Late morning | Islamic Arts Museum Malaysia |  | Lake Gardens | history |  |  |
| Late morning | The National Mosque, Masjid Negara | Robes are lent at the door | Lake Gardens | history |  | new |
| Late morning | Merdeka Square's colonial buildings |  | Merdeka Square | history |  |  |
| Midday | Central Market's crafts and batik | An art deco market hall | Chinatown | cities |  | new |
| Afternoon | Petronas Towers' skybridge |  | KLCC | cities |  |  |
| Afternoon | KLCC Park and the aquarium next door |  | KLCC | cities |  |  |
| Afternoon | Kampung Baru's wooden Malay houses | With the towers behind them | Kampung Baru | history |  | new |
| Afternoon | ⚑ Thean Hou Temple's lanterns |  | Robson Heights | history |  |  |
| Evening | Sunset from the KL Tower |  | Bukit Nanas | cities |  |  |
| Night | Rooftop bar facing the Petronas Towers |  | KLCC | cities |  |  |
| Night | Petaling Street's night market |  | Chinatown | food |  |  |
| Night | Bars along Changkat Bukit Bintang |  | Bukit Bintang | cities |  | new |

| Meal | Pick | Note | Area | Months | Changed |
| --- | --- | --- | --- | --- | --- |
| Breakfast | Roti canai and teh tarik at a mamak stall | Dip it in dhal curry | Anywhere |  | reworded from "Roti canai breakfast at a mamak stall" |
| Breakfast | Kaya toast and soft-boiled eggs at a kopitiam |  | Anywhere |  | new |
| Breakfast | Chee cheong fun from a hawker stall | Rice rolls with sweet sauce | Anywhere |  | new |
| Breakfast | Thosai and coffee at an Indian café | A crisp rice-and-lentil crêpe | Anywhere |  | new |
| Breakfast | Dim sum at a Chinatown teahouse |  | Chinatown |  | new |
| Lunch | Banana leaf rice at an Indian restaurant | Eat with your right hand | Anywhere |  | new |
| Lunch | Char kway teow and chicken rice at a food court |  | Anywhere |  | new |
| Lunch | Curry laksa at a hawker stall |  | Anywhere |  | new |
| Lunch | Nasi lemak in Kampung Baru | Coconut rice, sambal and anchovies | Kampung Baru |  | reworded from "Nasi lemak lunch in Kampung Baru" |
| Lunch | The food court in Suria KLCC | Under the Petronas Towers | KLCC |  | new |
| Lunch | Claypot chicken rice in Chinatown |  | Chinatown |  | new |
| Lunch | Vegetarian banana leaf meals by Batu Caves |  | Batu Caves |  | new |
| Dinner | Satay with peanut sauce at a hawker stall |  | Anywhere |  | new |
| Dinner | Tze char dishes at a Chinese coffee shop | Stir-fries to share | Anywhere |  | new |
| Dinner | Nasi kandar at an Indian Muslim restaurant | Rice with mixed curries | Anywhere |  | new |
| Dinner | Steamboat hot pot to share |  | Anywhere |  | new |
| Dinner | Grilled seafood and chicken wings on Jalan Alor |  | Bukit Bintang |  | reworded from "Jalan Alor's street food at dusk" |
| Dinner | Restaurants facing KLCC Park's fountain | The fountain shows at night | KLCC |  | new |

## Istanbul (16 sights, 17 meals)

**Areas:** Sultanahmet, Grand Bazaar, Eminönü, Beyoğlu, Beşiktaş, Kadıköy, Emirgan, Princes' Islands

| Time | Sight | Note | Area | Style | Months | Changed |
| --- | --- | --- | --- | --- | --- | --- |
| Early morning | The Blue Mosque at first light | Outside prayer times | Sultanahmet | history |  |  |
| Morning | Hagia Sophia |  | Sultanahmet | history |  |  |
| Morning | Day trip to the Princes' Islands (day trip) | Car-free Büyükada by ferry | Princes' Islands | nature |  | new |
| Late morning | Topkapı Palace and its harem |  | Sultanahmet | history |  |  |
| Late morning | The Basilica Cistern's columns underground |  | Sultanahmet | history |  |  |
| Late morning | Dolmabahçe Palace on the Bosphorus |  | Beşiktaş | history |  | new |
| Midday | Wander the Grand Bazaar's covered lanes |  | Grand Bazaar | food |  | reworded from "Grand Bazaar wander and lunch" |
| Afternoon | Spice Bazaar and the Süleymaniye Mosque |  | Eminönü | history |  |  |
| Afternoon | Bosphorus ferry to the Asian side |  | Kadıköy | cities |  |  |
| Afternoon | Kadıköy's market and seaside promenade |  | Kadıköy | food |  |  |
| Afternoon | İstiklal Avenue and its old red tram |  | Beyoğlu | cities |  | new |
| Afternoon | Tulips in Emirgan Park |  | Emirgan | nature | Apr |  |
| Evening | Sunset from Galata Tower |  | Beyoğlu | cities |  |  |
| Evening | A Bosphorus cruise at sunset | Boats leave from Eminönü | Eminönü | cities |  | new |
| Evening | ⚑ A whirling dervish ceremony in Sirkeci |  | Eminönü | history |  | new |
| Night | Rooftop views over the Golden Horn |  | Beyoğlu | cities |  |  |

| Meal | Pick | Note | Area | Months | Changed |
| --- | --- | --- | --- | --- | --- |
| Breakfast | A kahvaltı spread of cheeses, olives and eggs | Linger over endless tea | Anywhere |  | new |
| Breakfast | Menemen at a neighborhood café | Eggs with tomatoes and peppers | Anywhere |  | new |
| Breakfast | Börek from a corner börekçi | Flaky pastry with cheese or mince | Anywhere |  | new |
| Breakfast | Simit and tea on the Galata Bridge |  | Eminönü |  |  |
| Breakfast | The kahvaltı cafés on a Beşiktaş lane | A whole street of them | Beşiktaş |  | new |
| Lunch | Döner from a street counter |  | Anywhere |  | new |
| Lunch | Lahmacun and pide at a pide salonu |  | Anywhere |  | new |
| Lunch | Home-style dishes at an esnaf lokantası | Point at what you want | Anywhere |  | new |
| Lunch | Köfte at a Sultanahmet köfte house | With white bean salad | Sultanahmet |  | new |
| Lunch | Fish sandwiches from the boats at Eminönü | Balık ekmek by the Galata Bridge | Eminönü |  | new |
| Lunch | Stews and rice at a Grand Bazaar lokanta | Where the traders eat | Grand Bazaar |  | new |
| Dinner | Kebabs at an ocakbaşı grill | Sit by the fire | Anywhere |  | new |
| Dinner | Grilled fish at a fish restaurant | Ask what's in season | Anywhere |  | new |
| Dinner | Mantı, Turkish dumplings with yogurt |  | Anywhere |  | new |
| Dinner | Ottoman dishes on a Sultanahmet terrace | Views of the Blue Mosque | Sultanahmet |  | new |
| Dinner | Meze and rakı in Karaköy |  | Beyoğlu |  | reworded from "Meze dinner in Karaköy" |
| Dinner | Meyhanes on Kadıköy's back streets |  | Kadıköy |  | new |

## Singapore (14 sights, 18 meals)

**Areas:** Marina Bay, Civic District, Clarke Quay, Chinatown, Little India, Botanic Gardens, Sentosa, East Coast, Mandai

| Time | Sight | Note | Area | Style | Months | Changed |
| --- | --- | --- | --- | --- | --- | --- |
| Early morning | Singapore Botanic Gardens at sunrise | The orchid garden too | Botanic Gardens | nature |  |  |
| Morning | Gardens by the Bay's Cloud Forest |  | Marina Bay | nature |  |  |
| Late morning | Chinatown's Buddha Tooth Relic Temple |  | Chinatown | history |  |  |
| Late morning | Little India's temples and spice shops |  | Little India | history |  |  |
| Late morning | The Peranakan Museum's beadwork and porcelain |  | Civic District | history |  | new |
| Afternoon | Marina Bay Sands SkyPark views |  | Marina Bay | cities |  |  |
| Afternoon | National Gallery Singapore |  | Civic District | cities |  |  |
| Afternoon | Sentosa's beaches and cable car |  | Sentosa | beaches |  |  |
| Afternoon | East Coast Park by bike | Rentals along the beach | East Coast | beaches |  | new |
| Afternoon | A Singapore Sling at Raffles Hotel | Where it was first mixed | Civic District | cities |  | new |
| Evening | Supertree light show at Gardens by the Bay |  | Marina Bay | cities |  |  |
| Evening | The Spectra light and water show on Marina Bay |  | Marina Bay | cities |  | new |
| Night | Clarke Quay's riverside bars |  | Clarke Quay | cities |  |  |
| Night | Night Safari at the zoo |  | Mandai | nature |  |  |

| Meal | Pick | Note | Area | Months | Changed |
| --- | --- | --- | --- | --- | --- |
| Breakfast | Kaya toast and kopi at a kopitiam | With soft-boiled eggs | Anywhere |  | reworded from "Kaya toast breakfast at a kopitiam" |
| Breakfast | Roti prata at a hawker stall | Dip it in curry | Anywhere |  | new |
| Breakfast | Fried carrot cake at a hawker centre | Radish cake, not dessert | Anywhere |  | new |
| Breakfast | Dim sum in Chinatown |  | Chinatown |  | new |
| Breakfast | Thosai and teh tarik in Little India |  | Little India |  | new |
| Lunch | Laksa at a hawker centre |  | Anywhere |  | new |
| Lunch | Char kway teow at a hawker stall |  | Anywhere |  | new |
| Lunch | Hokkien mee at a hawker centre |  | Anywhere |  | new |
| Lunch | Chicken rice at Maxwell Food Centre |  | Chinatown |  | reworded from "Hawker lunch at Maxwell or Lau Pa Sat" |
| Lunch | Banana leaf curries in Little India |  | Little India |  | new |
| Lunch | Hawker stalls at Satay by the Bay | Inside Gardens by the Bay | Marina Bay |  | new |
| Dinner | Zi char dishes at a coffee shop | Stir-fries to share | Anywhere |  | new |
| Dinner | Bak kut teh, peppery pork rib soup |  | Anywhere |  | new |
| Dinner | Sambal stingray at a hawker centre |  | Anywhere |  | new |
| Dinner | Satay stalls outside Lau Pa Sat | The street fills with grills at night | Marina Bay |  | new |
| Dinner | Chili crab at East Coast Seafood Centre | Order buns for the sauce | East Coast |  | reworded from "Chili crab dinner on the East Coast" |
| Dinner | Fish head curry in Little India |  | Little India |  | new |
| Dinner | Riverside restaurants at Clarke Quay |  | Clarke Quay |  | new |

## Chicago (15 sights, 17 meals)

**Areas:** The Loop, Museum Campus, Streeterville, West Loop, Lincoln Park, Wrigleyville

| Time | Sight | Note | Area | Style | Months | Changed |
| --- | --- | --- | --- | --- | --- | --- |
| Early morning | Lakefront Trail at sunrise | From North Avenue Beach | Lincoln Park | nature |  |  |
| Morning | Art Institute of Chicago |  | The Loop | cities |  |  |
| Morning | Lincoln Park Zoo | Free to enter | Lincoln Park | nature |  | new |
| Late morning | ⚑ Architecture river cruise |  | The Loop | cities | Apr, May, Jun, Jul, Aug, Sep, Oct, Nov |  |
| Late morning | Millennium Park and Cloud Gate |  | The Loop | cities |  |  |
| Midday | The Chicago Riverwalk |  | The Loop | cities |  | new |
| Afternoon | Navy Pier and the lakefront |  | Streeterville | cities |  |  |
| Afternoon | Field Museum and the Museum Campus |  | Museum Campus | history |  |  |
| Afternoon | Skydeck's glass ledge at Willis Tower |  | The Loop | cities |  |  |
| Afternoon | Fulton Market's old warehouse streets | Now galleries, shops and bars | West Loop | cities |  | new |
| Afternoon | A Cubs game at Wrigley Field |  | Wrigleyville | cities | Apr, May, Jun, Jul, Aug, Sep |  |
| Evening | Sunset from 360 Chicago |  | Streeterville | cities |  |  |
| Evening | A show in the Loop's Theatre District |  | The Loop | cities |  | new |
| Evening | ⚑ Buckingham Fountain's evening light show |  | The Loop | cities | May, Jun, Jul, Aug, Sep, Oct | new |
| Night | Blues or jazz at a club | Halsted Street's blues bars | Lincoln Park | cities |  |  |

| Meal | Pick | Note | Area | Months | Changed |
| --- | --- | --- | --- | --- | --- |
| Breakfast | Coffee and a pastry at a neighborhood café |  | Anywhere |  | new |
| Breakfast | A skillet of eggs and potatoes at a diner |  | Anywhere |  | new |
| Breakfast | Pączki from a Polish bakery | Filled doughnuts | Anywhere |  | new |
| Breakfast | Pancakes at a classic Loop diner | An old-school counter | The Loop |  | reworded from "Breakfast at a classic Loop diner" |
| Breakfast | Cafés along Lincoln Park's leafy streets |  | Lincoln Park |  | new |
| Lunch | Deep-dish pizza at a Chicago pizzeria | Allow 45 minutes to bake | Anywhere |  | reworded from "Deep-dish pizza lunch" |
| Lunch | An Italian beef sandwich, dipped | Ask for hot giardiniera | Anywhere |  | new |
| Lunch | A Chicago-style hot dog | No ketchup | Anywhere |  | new |
| Lunch | Tacos at a Mexican taquería |  | Anywhere |  | new |
| Lunch | Cafés along the Chicago Riverwalk |  | The Loop |  | new |
| Lunch | Food stalls on Navy Pier |  | Streeterville |  | new |
| Dinner | Tavern-style thin-crust pizza | Cut in squares | Anywhere |  | new |
| Dinner | Pierogi and kielbasa at a Polish restaurant |  | Anywhere |  | new |
| Dinner | Smoked ribs at a barbecue joint |  | Anywhere |  | new |
| Dinner | Steaks at a classic Chicago steakhouse |  | The Loop |  | new |
| Dinner | Restaurants on the West Loop's Randolph Street | Book ahead | West Loop |  | reworded from "Dinner on the West Loop's restaurant row" |
| Dinner | Gastropubs in Lincoln Park |  | Lincoln Park |  | new |

## Beijing (14 sights, 16 meals)

**Areas:** Tiananmen, Temple of Heaven, Shichahai, Lama Temple, Wangfujing, Summer Palace, 798 Art District, Mutianyu

| Time | Sight | Note | Area | Style | Months | Changed |
| --- | --- | --- | --- | --- | --- | --- |
| Early morning | Tai chi in the Temple of Heaven's park |  | Temple of Heaven | history |  |  |
| Morning | The Forbidden City | Enter by the Meridian Gate | Tiananmen | history |  |  |
| Morning | Lama Temple's incense and prayer halls |  | Lama Temple | history |  | new |
| Late morning | Day trip to the Great Wall at Mutianyu (day trip) |  | Mutianyu | history |  |  |
| Late morning | Tiananmen Square |  | Tiananmen | history |  |  |
| Late morning | The National Museum of China | Bring your passport | Tiananmen | history |  | new |
| Midday | A hutong walk around Nanluoguxiang |  | Shichahai | cities |  | new |
| Afternoon | Jingshan Park's view over the palace roofs |  | Tiananmen | history |  |  |
| Afternoon | Summer Palace and Kunming Lake |  | Summer Palace | history |  |  |
| Afternoon | 798 Art District's galleries |  | 798 Art District | cities |  |  |
| Afternoon | The Drum and Bell Towers |  | Shichahai | history |  | new |
| Evening | Houhai Lake at dusk |  | Shichahai | cities |  |  |
| Evening | Qianmen Street's lanterns at dusk | South of Tiananmen Square | Tiananmen | cities |  | new |
| Night | ⚑ Wangfujing's night food street |  | Wangfujing | food |  |  |

| Meal | Pick | Note | Area | Months | Changed |
| --- | --- | --- | --- | --- | --- |
| Breakfast | Jianbing from a street stall | A crêpe with egg and a crisp cracker | Anywhere |  | reworded from "Jianbing breakfast from a street stall" |
| Breakfast | Baozi and soy milk at a bun shop |  | Anywhere |  | new |
| Breakfast | Congee with youtiao, fried dough sticks |  | Anywhere |  | new |
| Breakfast | Steamed buns at a hutong snack shop |  | Shichahai |  | new |
| Lunch | Zhajiangmian, Beijing's soybean-paste noodles |  | Anywhere |  | new |
| Lunch | Jiaozi at a dumpling house | Ordered by weight | Anywhere |  | new |
| Lunch | Hand-pulled noodles at a Lanzhou noodle shop |  | Anywhere |  | new |
| Lunch | Noodles in the hutongs near Nanluoguxiang | Courtyard restaurants off the lanes | Shichahai |  | reworded from "Lunch in the hutongs near Nanluoguxiang" |
| Lunch | Old snack shops on Qianmen Street |  | Tiananmen |  | new |
| Lunch | Cafés in the 798 Art District |  | 798 Art District |  | new |
| Dinner | Peking duck at a roast duck restaurant | Carved at the table | Anywhere |  | reworded from "Peking duck dinner" |
| Dinner | Mongolian hot pot with sliced lamb | Copper pots, old Beijing style | Anywhere |  | new |
| Dinner | Lamb skewers at a night stall | With cumin and chili | Anywhere |  | new |
| Dinner | Old Beijing dishes on Qianmen Street |  | Tiananmen |  | new |
| Dinner | Lakeside restaurants at Houhai |  | Shichahai |  | new |
| Dinner | ⚑ Spicy crayfish on Gui Jie | A street of red lanterns | Lama Temple |  | new |

## Amsterdam (15 sights, 18 meals)

**Areas:** Centrum, Jordaan, Museumplein, Leidseplein, De Pijp, Oud-West, Noord, Keukenhof

| Time | Sight | Note | Area | Style | Months | Changed |
| --- | --- | --- | --- | --- | --- | --- |
| Early morning | Canal walk at dawn along the Prinsengracht |  | Jordaan | cities |  |  |
| Morning | Rijksmuseum's Dutch masters |  | Museumplein | history |  |  |
| Morning | Bike through the Vondelpark |  | Museumplein | nature |  |  |
| Morning | Keukenhof's tulip fields (day trip) | Buses from Schiphol and Leiden | Keukenhof | nature | Mar, Apr, May |  |
| Late morning | Van Gogh Museum | Book ahead | Museumplein | cities |  |  |
| Late morning | Anne Frank House | Tickets go fast | Jordaan | history |  |  |
| Late morning | Dam Square and the Royal Palace |  | Centrum | history |  | new |
| Midday | Albert Cuyp Market's stalls | Fresh stroopwafels | De Pijp | food |  | new |
| Midday | De Hallen's shops and the Ten Katemarkt | Next to the Foodhallen | Oud-West | cities |  | new |
| Afternoon | The Jordaan's lanes and brown cafés |  | Jordaan | cities |  |  |
| Afternoon | Canal cruise from Centraal |  | Centrum | cities |  |  |
| Afternoon | NDSM wharf by free ferry |  | Noord | cities |  |  |
| Evening | Sunset from the A'DAM Lookout |  | Noord | cities |  |  |
| Night | Live music at Paradiso or Melkweg |  | Leidseplein | cities |  |  |
| Night | Jazz at the Bimhuis | On the IJ waterfront | Centrum | cities |  | new |

| Meal | Pick | Note | Area | Months | Changed |
| --- | --- | --- | --- | --- | --- |
| Breakfast | Hagelslag on buttered bread at a café | Chocolate sprinkles, very Dutch | Anywhere |  | new |
| Breakfast | Coffee and a warm stroopwafel |  | Anywhere |  | new |
| Breakfast | An uitsmijter at a café | Fried eggs on bread with ham | Anywhere |  | new |
| Breakfast | Appeltaart at a Jordaan café | With whipped cream | Jordaan |  | new |
| Lunch | Herring from a street stand | Raw, with onions and pickles | Anywhere |  | new |
| Lunch | A broodje kroket from a snack bar | A croquette on a bun with mustard | Anywhere |  | new |
| Lunch | Pancakes at a pannenkoekenhuis | Plate-sized, sweet or savory | Anywhere |  | new |
| Lunch | Food stalls at the Foodhallen | In an old tram depot | Oud-West |  | reworded from "Lunch at the Foodhallen" |
| Lunch | Cafés around Museumplein |  | Museumplein |  | new |
| Lunch | Broodjes at a Jordaan brown café |  | Jordaan |  | new |
| Lunch | Fries with mayo from a frites stand in Centrum |  | Centrum |  | new |
| Dinner | Indonesian rijsttafel, a feast of small dishes | Order it for two or more | Anywhere |  | reworded from "Indonesian rijsttafel dinner" |
| Dinner | Stamppot and sausage at a Dutch restaurant | Mash with kale, best in winter | Anywhere |  | new |
| Dinner | Surinamese roti with chicken curry |  | Anywhere |  | new |
| Dinner | Canal-side restaurants in the Jordaan |  | Jordaan |  | new |
| Dinner | Dim sum on the Zeedijk | Amsterdam's small Chinatown | Centrum |  | new |
| Dinner | Restaurants in De Pijp | Every cuisine on a few streets | De Pijp |  | new |
| Dinner | Bistros around the Concertgebouw |  | Museumplein |  | new |

## Atlanta (15 sights, 18 meals)

**Areas:** Downtown, Midtown, Old Fourth Ward, Sweet Auburn, Little Five Points, Stone Mountain

| Time | Sight | Note | Area | Style | Months | Changed |
| --- | --- | --- | --- | --- | --- | --- |
| Early morning | Morning walk on the BeltLine Eastside Trail |  | Old Fourth Ward | cities |  |  |
| Morning | Martin Luther King Jr. National Historical Park |  | Sweet Auburn | history |  |  |
| Morning | Sweet Auburn Curb Market's stalls | A city market since 1918 | Sweet Auburn | food |  | new |
| Morning | Day trip to Stone Mountain Park (day trip) | A granite dome with a summit trail | Stone Mountain | nature |  | new |
| Late morning | Georgia Aquarium |  | Downtown | cities |  |  |
| Late morning | World of Coca-Cola |  | Downtown | cities |  |  |
| Midday | Centennial Olympic Park |  | Downtown | cities |  | new |
| Afternoon | Atlanta Botanical Garden |  | Midtown | nature |  |  |
| Afternoon | Center for Civil and Human Rights |  | Downtown | history |  |  |
| Afternoon | High Museum of Art |  | Midtown | cities |  |  |
| Afternoon | Piedmont Park's lawns and lake |  | Midtown | nature |  | new |
| Evening | Sunset from the Ponce City Market rooftop |  | Old Fourth Ward | cities |  |  |
| Evening | A show at the Fox Theatre | A 1929 movie palace | Midtown | cities |  | new |
| Night | Live music in Little Five Points |  | Little Five Points | cities |  |  |
| Night | Bars along Edgewood Avenue |  | Sweet Auburn | cities |  | new |

| Meal | Pick | Note | Area | Months | Changed |
| --- | --- | --- | --- | --- | --- |
| Breakfast | Biscuits and gravy at a Southern café |  | Anywhere |  | reworded from "Biscuits for breakfast" |
| Breakfast | Chicken and waffles at a soul food spot |  | Anywhere |  | new |
| Breakfast | Shrimp and grits at a diner |  | Anywhere |  | new |
| Breakfast | Waffles at a Waffle House | Born near Atlanta in 1955 | Anywhere |  | new |
| Breakfast | Coffee and a pastry on the BeltLine | Cafés along the Eastside Trail | Old Fourth Ward |  | new |
| Lunch | A meat-and-three plate at a Southern diner | Pick three sides | Anywhere |  | new |
| Lunch | Pulled pork at a barbecue joint |  | Anywhere |  | new |
| Lunch | Lemon pepper wings | An Atlanta favorite | Anywhere |  | new |
| Lunch | Food hall stalls at Ponce City Market |  | Old Fourth Ward |  | reworded from "Lunch at Ponce City Market" |
| Lunch | Chili dogs at The Varsity | A drive-in since 1928 | Midtown |  | new |
| Lunch | Food trucks and cafés by Centennial Olympic Park |  | Downtown |  | new |
| Dinner | Southern fried chicken with collards | Mac and cheese on the side | Anywhere |  | reworded from "Fried chicken dinner" |
| Dinner | Catfish and hushpuppies at a fish house |  | Anywhere |  | new |
| Dinner | Southern small plates at a farm-to-table spot |  | Anywhere |  | new |
| Dinner | Soul food in Sweet Auburn | Try the smothered pork chops | Sweet Auburn |  | new |
| Dinner | Restaurants around Centennial Olympic Park |  | Downtown |  | new |
| Dinner | Restaurants on Midtown's Peachtree Street |  | Midtown |  | new |
| Dinner | Burgers and pubs in Little Five Points |  | Little Five Points |  | new |

## Dallas–Fort Worth (14 sights, 17 meals)

**Areas:** Downtown Dallas, Arts District, Deep Ellum, Bishop Arts District, White Rock Lake, Fort Worth Stockyards, Cultural District, Arlington

| Time | Sight | Note | Area | Style | Months | Changed |
| --- | --- | --- | --- | --- | --- | --- |
| Early morning | Sunrise walk around White Rock Lake |  | White Rock Lake | nature |  |  |
| Morning | The Sixth Floor Museum at Dealey Plaza |  | Downtown Dallas | history |  |  |
| Late morning | Fort Worth Stockyards' cattle drive |  | Fort Worth Stockyards | history |  |  |
| Late morning | Dallas Arboretum | On the shore of White Rock Lake | White Rock Lake | nature |  |  |
| Late morning | The Kimbell Art Museum in Fort Worth | Louis Kahn's vaulted galleries | Cultural District | cities |  | new |
| Midday | The Nasher Sculpture Center |  | Arts District | cities |  | new |
| Afternoon | Dallas Museum of Art and the Arts District |  | Arts District | cities |  |  |
| Afternoon | Klyde Warren Park |  | Arts District | cities |  |  |
| Afternoon | AT&T Stadium tour in Arlington |  | Arlington | cities |  |  |
| Afternoon | Bishop Arts District's shops and murals |  | Bishop Arts District | cities |  | new |
| Evening | Sunset from Reunion Tower |  | Downtown Dallas | cities |  |  |
| Night | Live music in Deep Ellum |  | Deep Ellum | cities |  |  |
| Night | Rodeo night at the Stockyards | Weekend nights | Fort Worth Stockyards | history |  |  |
| Night | Two-stepping at Billy Bob's Texas | A huge honky-tonk | Fort Worth Stockyards | cities |  | new |

| Meal | Pick | Note | Area | Months | Changed |
| --- | --- | --- | --- | --- | --- |
| Breakfast | Egg-and-potato tacos from a taquería | With salsa verde | Anywhere |  | reworded from "Breakfast tacos" |
| Breakfast | Kolaches from a Czech bakery | A Texas favorite | Anywhere |  | new |
| Breakfast | Biscuits and gravy at a diner |  | Anywhere |  | new |
| Breakfast | Migas at a Tex-Mex café | Eggs with crisp tortilla strips | Anywhere |  | new |
| Breakfast | Coffee and pastries in Bishop Arts |  | Bishop Arts District |  | new |
| Lunch | Brisket at a Texas barbecue joint | Ordered by the pound | Anywhere |  | reworded from "Barbecue lunch" |
| Lunch | Tex-Mex enchiladas with chili gravy |  | Anywhere |  | new |
| Lunch | Chicken-fried steak with cream gravy |  | Anywhere |  | new |
| Lunch | Burgers at a Stockyards saloon |  | Fort Worth Stockyards |  | new |
| Lunch | Food trucks at Klyde Warren Park |  | Arts District |  | new |
| Dinner | Sizzling fajitas at a Tex-Mex restaurant |  | Anywhere |  | new |
| Dinner | Beef ribs at a barbecue joint |  | Anywhere |  | new |
| Dinner | A bowl of Texas chili, no beans |  | Anywhere |  | new |
| Dinner | Steaks in a Fort Worth steakhouse | Cowboy-sized ribeyes | Fort Worth Stockyards |  | reworded from "Steak dinner in Fort Worth" |
| Dinner | Restaurants by Klyde Warren Park | In Uptown, across the deck park | Arts District |  | new |
| Dinner | Pizza and craft beer in Deep Ellum |  | Deep Ellum |  | new |
| Dinner | Restaurants in the Bishop Arts District |  | Bishop Arts District |  | new |

## Delhi (14 sights, 17 meals)

**Areas:** Old Delhi, India Gate, Lodhi Garden, Nizamuddin, Mehrauli, Hauz Khas, INA, Kalkaji, Akshardham, Agra

| Time | Sight | Note | Area | Style | Months | Changed |
| --- | --- | --- | --- | --- | --- | --- |
| Early morning | Lodhi Garden at sunrise |  | Lodhi Garden | nature |  |  |
| Early morning | ⚑ Day trip to Agra's Taj Mahal (day trip) | Leave before dawn | Agra | history |  |  |
| Morning | Red Fort |  | Old Delhi | history |  |  |
| Morning | Jama Masjid and the lanes of Chandni Chowk |  | Old Delhi | history |  |  |
| Late morning | Humayun's Tomb |  | Nizamuddin | history |  |  |
| Late morning | Qutub Minar |  | Mehrauli | history |  |  |
| Late morning | The National Museum on Janpath |  | India Gate | history |  | new |
| Afternoon | India Gate and Kartavya Path |  | India Gate | history |  |  |
| Afternoon | Lotus Temple |  | Kalkaji | history |  |  |
| Afternoon | Dilli Haat's crafts and food |  | INA | food |  |  |
| Afternoon | Hauz Khas's lake, ruins and deer park |  | Hauz Khas | nature |  | new |
| Evening | Sound and light show at the Red Fort |  | Old Delhi | history |  |  |
| Evening | Qawwali at the Nizamuddin Dargah | Thursday evenings | Nizamuddin | history |  | new |
| Night | Akshardham's evening water show |  | Akshardham | history |  |  |

| Meal | Pick | Note | Area | Months | Changed |
| --- | --- | --- | --- | --- | --- |
| Breakfast | Chole bhature at a dhaba | Spicy chickpeas with fried bread | Anywhere |  | new |
| Breakfast | Masala chai and samosas from a chai stall |  | Anywhere |  | new |
| Breakfast | Idli and dosa at a South Indian café |  | Anywhere |  | new |
| Breakfast | Bedmi puri and potato curry in Old Delhi |  | Old Delhi |  | new |
| Breakfast | Coffee and pastries at Khan Market | Next to Lodhi Garden | Lodhi Garden |  | new |
| Lunch | A thali at a vegetarian restaurant |  | Anywhere |  | new |
| Lunch | Rajma chawal, Delhi's beans and rice |  | Anywhere |  | new |
| Lunch | Chaat from a street stall | Golgappe and aloo tikki | Anywhere |  | new |
| Lunch | Parathas in Chandni Chowk | On Paratha Wali Gali | Old Delhi |  |  |
| Lunch | Andhra meals at Andhra Bhavan | Rice and curries on a banana leaf | India Gate |  | new |
| Lunch | Restaurants by the Qutub Minar |  | Mehrauli |  | new |
| Dinner | Butter chicken at a Punjabi restaurant | Delhi claims the invention | Anywhere |  | new |
| Dinner | Dal makhani and tandoori breads |  | Anywhere |  | new |
| Dinner | Tandoori chicken at a dhaba |  | Anywhere |  | new |
| Dinner | Mutton korma and kebabs at Karim's | Near Jama Masjid since 1913 | Old Delhi |  | new |
| Dinner | Kebabs on the lanes by the Nizamuddin Dargah |  | Nizamuddin |  | new |
| Dinner | Restaurants and rooftops in Hauz Khas Village |  | Hauz Khas |  | reworded from "Dinner in Hauz Khas Village" |

## Denver (16 sights, 18 meals)

**Areas:** LoDo, Civic Center, RiNo, Highland, Cheesman Park, Golden, Red Rocks, Rocky Mountain NP, Summit County

| Time | Sight | Note | Area | Style | Months | Changed |
| --- | --- | --- | --- | --- | --- | --- |
| Early morning | Red Rocks Amphitheatre at sunrise |  | Red Rocks | nature |  |  |
| Morning | Foothills hike above Golden |  | Golden | nature |  |  |
| Morning | Day trip to Rocky Mountain National Park (day trip) | About 90 minutes northwest | Rocky Mountain NP | nature |  |  |
| Morning | Skiing at a resort off I-70 (day trip) |  | Summit County | snow | Jan, Feb, Mar, Dec |  |
| Late morning | Denver Art Museum |  | Civic Center | cities |  |  |
| Late morning | Colorado State Capitol and Civic Center |  | Civic Center | history |  |  |
| Late morning | ⚑ The Denver Mint's coin tour | Book ahead | Civic Center | history |  | new |
| Midday | RiNo's street murals |  | RiNo | cities |  | new |
| Afternoon | Larimer Square and LoDo |  | LoDo | cities |  |  |
| Afternoon | Denver Botanic Gardens |  | Cheesman Park | nature |  |  |
| Afternoon | Brewery tour in RiNo |  | RiNo | food |  |  |
| Afternoon | LoHi's shops and Victorian side streets |  | Highland | cities |  | new |
| Evening | Sunset over the Rockies from Lookout Mountain |  | Golden | nature |  |  |
| Evening | A concert at Red Rocks |  | Red Rocks | cities | May, Jun, Jul, Aug, Sep |  |
| Evening | A Rockies game at Coors Field |  | LoDo | cities | Apr, May, Jun, Jul, Aug, Sep | new |
| Night | Comedy or jazz downtown |  | LoDo | cities |  |  |

| Meal | Pick | Note | Area | Months | Changed |
| --- | --- | --- | --- | --- | --- |
| Breakfast | A burrito smothered in green chile |  | Anywhere |  | reworded from "Breakfast burrito" |
| Breakfast | A Denver omelet at a neighborhood diner | Ham, peppers and onions | Anywhere |  | new |
| Breakfast | Coffee and a cinnamon roll at a local roaster |  | Anywhere |  | new |
| Breakfast | Coffee and pastries in Union Station's Great Hall |  | LoDo |  | new |
| Breakfast | Cafés on Golden's Washington Avenue |  | Golden |  | new |
| Lunch | A bison burger | Colorado-raised | Anywhere |  | new |
| Lunch | Tacos from a taquería |  | Anywhere |  | new |
| Lunch | Pho at a Vietnamese noodle shop |  | Anywhere |  | new |
| Lunch | Cafés and bars in Union Station |  | LoDo |  | reworded from "Lunch at Union Station" |
| Lunch | ⚑ Food trucks in Civic Center Park |  | Civic Center | May, Jun, Jul, Aug, Sep | new |
| Lunch | Food halls in RiNo |  | RiNo |  | new |
| Dinner | Bison steak at a Western steakhouse |  | Anywhere |  | new |
| Dinner | Green chile stew at a Mexican restaurant | A Denver staple | Anywhere |  | new |
| Dinner | Craft beer and pub fare at a brewpub |  | Anywhere |  | new |
| Dinner | Restaurants around Larimer Square |  | LoDo |  | new |
| Dinner | Restaurants in RiNo's old warehouses |  | RiNo |  | new |
| Dinner | Restaurants on Highland's 32nd Avenue |  | Highland |  | reworded from "Dinner in the Highlands" |
| Dinner | Restaurants in the Golden Triangle | Near the art museum | Civic Center |  | new |

## Guangzhou (14 sights, 16 meals)

**Areas:** Zhujiang New Town, Yuexiu, Beijing Road, Xiguan, Shamian Island, Baiyun Mountain, Foshan

| Time | Sight | Note | Area | Style | Months | Changed |
| --- | --- | --- | --- | --- | --- | --- |
| Early morning | Morning tai chi in Yuexiu Park |  | Yuexiu | history |  |  |
| Morning | Chen Clan Ancestral Hall |  | Xiguan | history |  |  |
| Morning | Day trip to Foshan's Ancestral Temple (day trip) | Linked to Guangzhou by metro | Foshan | history |  | new |
| Late morning | Shamian Island's colonial streets |  | Shamian Island | history |  |  |
| Late morning | Guangdong Museum |  | Zhujiang New Town | history |  |  |
| Late morning | Sun Yat-sen Memorial Hall |  | Yuexiu | history |  | new |
| Midday | Enning Road's arcades and Shangxiajiu street | Old Xiguan shophouses | Xiguan | cities |  | new |
| Afternoon | ⚑ Canton Tower views |  | Zhujiang New Town | cities |  |  |
| Afternoon | Huacheng Square and the opera house |  | Zhujiang New Town | cities |  |  |
| Afternoon | Baiyun Mountain |  | Baiyun Mountain | nature |  |  |
| Afternoon | Beijing Road and its old road under glass |  | Beijing Road | history |  | new |
| Evening | Pearl River night cruise |  | Beijing Road | cities |  |  |
| Evening | A riverside walk on Yanjiang Road |  | Beijing Road | cities |  | new |
| Night | Canton Tower lit up from the river |  | Zhujiang New Town | cities |  |  |

| Meal | Pick | Note | Area | Months | Changed |
| --- | --- | --- | --- | --- | --- |
| Breakfast | Dim sum and tea at an old teahouse | Har gow and char siu bao | Anywhere |  | reworded from "Dim sum breakfast at a teahouse" |
| Breakfast | Cheung fun rice rolls from a street stall |  | Anywhere |  | new |
| Breakfast | Congee with century egg and pork |  | Anywhere |  | new |
| Breakfast | Coffee in a colonial villa on Shamian Island |  | Shamian Island |  | new |
| Lunch | Roast goose and char siu over rice |  | Anywhere |  | new |
| Lunch | Claypot rice at a local eatery |  | Anywhere |  | new |
| Lunch | Beef ho fun, wok-fried rice noodles |  | Anywhere |  | new |
| Lunch | Wonton noodles and roast meats in Xiguan |  | Xiguan |  | reworded from "Cantonese lunch in Xiguan" |
| Lunch | Cantonese restaurants in Zhujiang New Town's malls |  | Zhujiang New Town |  | new |
| Lunch | Snack shops along Beijing Road |  | Beijing Road |  | new |
| Dinner | Steamed fish and seafood picked from the tank |  | Anywhere |  | new |
| Dinner | White-cut chicken with ginger and scallion |  | Anywhere |  | new |
| Dinner | Slow-boiled soup and stir-fries at a family restaurant |  | Anywhere |  | new |
| Dinner | Late-night siu yeh at a street stall | Skewers, congee and noodles | Anywhere |  | new |
| Dinner | Riverside restaurants facing the Canton Tower |  | Zhujiang New Town |  | new |
| Dinner | Cantonese restaurants off Beijing Road |  | Beijing Road |  | reworded from "Dinner on Beijing Road" |

## Madrid (14 sights, 18 meals)

**Areas:** Sol, Paseo del Prado, Retiro, Palacio, La Latina, Gran Vía, Plaza de España, Toledo

| Time | Sight | Note | Area | Style | Months | Changed |
| --- | --- | --- | --- | --- | --- | --- |
| Early morning | Retiro Park at sunrise |  | Retiro | nature |  |  |
| Morning | Prado Museum |  | Paseo del Prado | history |  |  |
| Morning | Day trip to Toledo (day trip) | Half an hour by fast train | Toledo | history |  |  |
| Morning | El Rastro flea market | Sunday mornings only | La Latina | cities |  |  |
| Late morning | Royal Palace of Madrid |  | Palacio | history |  |  |
| Late morning | Reina Sofía and Guernica |  | Paseo del Prado | cities |  |  |
| Midday | Almudena Cathedral, beside the palace |  | Palacio | history |  | new |
| Afternoon | Plaza Mayor and the old town |  | Sol | history |  |  |
| Afternoon | Thyssen-Bornemisza Museum |  | Paseo del Prado | cities |  |  |
| Afternoon | Gran Vía's shops and rooftops |  | Gran Vía | cities |  |  |
| Afternoon | Rowing on the Retiro's lake and the Crystal Palace |  | Retiro | nature |  | new |
| Evening | Sunset at the Temple of Debod |  | Plaza de España | history |  |  |
| Evening | Tapas crawl in La Latina |  | La Latina | food |  |  |
| Night | Flamenco show |  | La Latina | cities |  |  |

| Meal | Pick | Note | Area | Months | Changed |
| --- | --- | --- | --- | --- | --- |
| Breakfast | Tostada con tomate and a café con leche | Toast with tomato and olive oil | Anywhere |  | new |
| Breakfast | Tortilla española by the slice at a bar |  | Anywhere |  | new |
| Breakfast | A napolitana de chocolate from a bakery |  | Anywhere |  | new |
| Breakfast | Churros and chocolate at San Ginés | Since 1894 | Sol |  |  |
| Lunch | The menú del día at a neighborhood bar | Three courses, bread and wine | Anywhere |  | new |
| Lunch | Cocido madrileño, the chickpea stew | Best in winter | Anywhere |  | new |
| Lunch | Huevos rotos at a tapas bar | Fried eggs over potatoes and ham | Anywhere |  | new |
| Lunch | Tapas stalls at Mercado de San Miguel |  | Sol |  | reworded from "Lunch at Mercado de San Miguel" |
| Lunch | A bocadillo de calamares near Plaza Mayor | A fried squid sandwich | Sol |  | new |
| Lunch | Tapas in the Barrio de las Letras | Steps from the Prado | Paseo del Prado |  | new |
| Lunch | Vermouth and tapas after the Rastro |  | La Latina |  | new |
| Dinner | Jamón ibérico and wine at a tapas bar |  | Anywhere |  | new |
| Dinner | Patatas bravas and croquetas at a bar |  | Anywhere |  | new |
| Dinner | Seafood at a marisquería |  | Anywhere |  | new |
| Dinner | Roast suckling pig at Botín | Open since 1725 | Sol |  | new |
| Dinner | The taverns of Calle Cava Baja |  | La Latina |  | new |
| Dinner | ⚑ Wine bars around Plaza de Santa Ana |  | Paseo del Prado |  | new |
| Dinner | Rooftop terraces on Gran Vía |  | Gran Vía |  | new |

## Seoul (16 sights, 17 meals)

**Areas:** Jongno, Myeongdong, Namsan, Hongdae, Yeouido, Yongsan, DMZ

| Time | Sight | Note | Area | Style | Months | Changed |
| --- | --- | --- | --- | --- | --- | --- |
| Early morning | Gyeongbokgung Palace as it opens |  | Jongno | history |  |  |
| Morning | Bukchon Hanok Village |  | Jongno | history |  |  |
| Morning | ⚑ DMZ tour, booked ahead (day trip) | Bring your passport | DMZ | history |  |  |
| Late morning | National Museum of Korea |  | Yongsan | history |  |  |
| Late morning | Changdeokgung and its Secret Garden |  | Jongno | history |  |  |
| Late morning | The War Memorial of Korea |  | Yongsan | history |  | new |
| Midday | Gwanghwamun Square and King Sejong's statue |  | Jongno | history |  | new |
| Afternoon | Insadong's tea houses and crafts |  | Jongno | cities |  |  |
| Afternoon | Ikseon-dong's hanok cafés and alleys |  | Jongno | cities |  | new |
| Afternoon | Hike up Namsan to N Seoul Tower |  | Namsan | nature |  |  |
| Afternoon | Han River park by bike |  | Yeouido | nature |  |  |
| Afternoon | Cherry blossoms along Yeouido |  | Yeouido | nature | Apr |  |
| Afternoon | Autumn leaves in the palace gardens |  | Jongno | nature | Oct, Nov |  |
| Evening | A walk along the Cheonggyecheon stream at dusk |  | Jongno | cities |  | new |
| Evening | Myeongdong's street food |  | Myeongdong | food |  |  |
| Night | Hongdae's music and nightlife |  | Hongdae | cities |  |  |

| Meal | Pick | Note | Area | Months | Changed |
| --- | --- | --- | --- | --- | --- |
| Breakfast | Haejangguk, the morning soup |  | Anywhere |  | new |
| Breakfast | Toast from a street stall | Egg, cabbage and a little sugar | Anywhere |  | new |
| Breakfast | Juk at a rice porridge shop | Try pumpkin or abalone | Anywhere |  | new |
| Breakfast | Pastries and coffee at a Seoul café |  | Anywhere |  | new |
| Breakfast | Mung bean pancakes and gimbap at Gwangjang Market |  | Jongno |  | reworded from "Breakfast at Gwangjang Market" |
| Lunch | Bibimbap at a Korean restaurant |  | Anywhere |  | reworded from "Bibimbap lunch" |
| Lunch | Kimchi stew at a neighborhood restaurant |  | Anywhere |  | new |
| Lunch | Tteokbokki and fried snacks at a bunsik shop |  | Anywhere |  | new |
| Lunch | Naengmyeon, cold buckwheat noodles | A summer favorite | Anywhere | Jun, Jul, Aug | new |
| Lunch | Samgyetang near Gyeongbokgung | Ginseng chicken soup | Jongno |  | new |
| Lunch | Kalguksu noodle soup in Myeongdong |  | Myeongdong |  | new |
| Dinner | Korean barbecue, grilled at your table | Pork belly with lettuce wraps | Anywhere |  | reworded from "Korean barbecue dinner" |
| Dinner | Fried chicken and beer | Chimaek, as Seoul calls it | Anywhere |  | new |
| Dinner | Dakgalbi, spicy stir-fried chicken |  | Anywhere |  | new |
| Dinner | Pojangmacha tents in Jongno | Soju and snacks under the tarp | Jongno |  | new |
| Dinner | Restaurants on Hongdae's side streets |  | Hongdae |  | new |
| Dinner | Global restaurants in Itaewon |  | Yongsan |  | new |

## Shanghai (15 sights, 18 meals)

**Areas:** The Bund, Old Town, People's Square, French Concession, Pudong, Jing'an, Zhujiajiao

| Time | Sight | Note | Area | Style | Months | Changed |
| --- | --- | --- | --- | --- | --- | --- |
| Early morning | The Bund at sunrise |  | The Bund | cities |  |  |
| Early morning | Tai chi and dancing in Fuxing Park | Locals gather from dawn | French Concession | cities |  | new |
| Morning | Yu Garden and the old town |  | Old Town | history |  |  |
| Morning | Day trip to Zhujiajiao water town (day trip) | Metro line 17 runs there | Zhujiajiao | history |  |  |
| Late morning | Shanghai Museum |  | People's Square | history |  |  |
| Late morning | Jade Buddha Temple |  | Jing'an | history |  |  |
| Late morning | Wukang Road's plane trees and old villas |  | French Concession | history |  | new |
| Midday | Jing'an Temple's gilded halls |  | Jing'an | history |  | new |
| Afternoon | Tianzifang's lanes and shops |  | French Concession | cities |  |  |
| Afternoon | Xintiandi's shikumen lanes | Restored stone-gate houses | French Concession | cities |  | new |
| Afternoon | Shanghai Tower's observation deck |  | Pudong | cities |  |  |
| Afternoon | Nanjing Road's walking street |  | People's Square | cities |  |  |
| Evening | Huangpu River cruise |  | The Bund | cities |  |  |
| Evening | The Pudong skyline from the Bund at night |  | The Bund | cities |  |  |
| Night | Jazz at the Peace Hotel |  | The Bund | cities |  |  |

| Meal | Pick | Note | Area | Months | Changed |
| --- | --- | --- | --- | --- | --- |
| Breakfast | Xiaolongbao in an Old Town dumpling house | Nibble a hole and sip the soup | Old Town |  | reworded from "Xiaolongbao breakfast" |
| Breakfast | Shengjian bao, pan-fried pork buns | Crisp bottoms, soup inside | Anywhere |  | new |
| Breakfast | Cifantuan, sticky rice rolled round youtiao | Sweet or savory, from a street stall | Anywhere |  | new |
| Breakfast | Jianbing, an egg crepe from a street cart | Folded round a crisp cracker | Anywhere |  | new |
| Lunch | Shanghainese home cooking in the French Concession | Try the hongshao rou | French Concession |  | reworded from "Lunch in the former French Concession" |
| Lunch | Scallion oil noodles at a noodle shop | Cong you ban mian | Anywhere |  | new |
| Lunch | Pork and shepherd's purse wontons in soup | The big Shanghai kind | Anywhere |  | new |
| Lunch | Noodles topped with a fried pork chop | An old Shanghai noodle-shop dish | Anywhere |  | new |
| Lunch | Snacks in the Yu Garden bazaar | Try tangyuan, sweet rice balls | Old Town |  | new |
| Lunch | Dim sum in a grand hotel on the Bund | Cantonese, served at midday | The Bund |  | new |
| Lunch | Zongzi and braised pork by Zhujiajiao's canals | Sticky rice wrapped in bamboo leaves | Zhujiajiao |  | new |
| Dinner | Hongshao rou in a Shanghainese restaurant | Start with drunken chicken | Anywhere |  | new |
| Dinner | Shanghainese dishes at a Bund rooftop restaurant | Ask for a table facing Pudong | The Bund |  | new |
| Dinner | Old Shanghai dishes in a French Concession villa | Book ahead on weekends | French Concession |  | new |
| Dinner | Hot pot with a split spicy and mild broth | Order lamb, tofu and greens | Anywhere |  | new |
| Dinner | Lamb skewers at a late-night shaokao spot | Dusted with cumin and chili | Anywhere |  | new |
| Dinner | A restaurant high in a Pudong skyscraper | Book a window table | Pudong |  | new |
| Dinner | Hairy crab in season | Shanghai's autumn treat | Anywhere | Oct, Nov, Dec | new |

## Shenzhen (13 sights, 16 meals)

**Areas:** Futian, Overseas Chinese Town, Dongmen, Shekou, Shenzhen Bay, Dafen, Dameisha, Dapeng

| Time | Sight | Note | Area | Style | Months | Changed |
| --- | --- | --- | --- | --- | --- | --- |
| Early morning | Sunrise in Lianhuashan Park | Deng Xiaoping's statue tops the hill | Futian | nature |  |  |
| Morning | OCT Loft's galleries and cafés |  | Overseas Chinese Town | cities |  |  |
| Morning | Day trip to Dapeng Fortress and Xichong Beach (day trip) | About 90 minutes east by car | Dapeng | history |  | new |
| Late morning | Splendid China Folk Village |  | Overseas Chinese Town | history |  |  |
| Late morning | Huaqiangbei's electronics markets |  | Futian | cities |  |  |
| Midday | Shenzhen Museum at the Civic Center | The story of the reform years | Futian | history |  | new |
| Afternoon | Shenzhen Bay Park by bike |  | Shenzhen Bay | nature |  |  |
| Afternoon | Window of the World's miniature landmarks |  | Overseas Chinese Town | cities |  | new |
| Afternoon | Dafen Oil Painting Village |  | Dafen | cities |  |  |
| Afternoon | Dameisha Beach |  | Dameisha | beaches |  |  |
| Evening | Ping An Finance Centre's sky deck at dusk |  | Futian | cities |  |  |
| Night | Dongmen's pedestrian streets at night |  | Dongmen | cities |  | new |
| Night | ⚑ Sea World Shekou at night |  | Shekou | cities |  |  |

| Meal | Pick | Note | Area | Months | Changed |
| --- | --- | --- | --- | --- | --- |
| Breakfast | Dim sum and tea in a Cantonese teahouse | Har gow, siu mai and a pot of tea | Anywhere |  | reworded from "Dim sum breakfast" |
| Breakfast | Cheung fun, steamed rice noodle rolls | Shrimp or beef, with sweet soy | Anywhere |  | new |
| Breakfast | Century egg and pork congee | With a youtiao to dip | Anywhere |  | new |
| Breakfast | Coffee and pastries at an OCT Loft café |  | Overseas Chinese Town |  | new |
| Lunch | Street snacks in Dongmen's old market lanes | Fish balls, skewers and sweets | Dongmen |  | reworded from "Lunch in Dongmen" |
| Lunch | Roast goose over rice at a siu mei shop | Add a little char siu | Anywhere |  | new |
| Lunch | Wonton noodles in a Cantonese noodle shop | Thin egg noodles, shrimp wontons | Anywhere |  | new |
| Lunch | Clay pot rice with Chinese sausage | Scrape up the crispy bottom | Anywhere |  | new |
| Lunch | Hakka salt-baked chicken in a Futian restaurant | With stuffed tofu on the side | Futian |  | new |
| Lunch | Cafés and noodle bars in OCT Loft | Between the galleries | Overseas Chinese Town |  | new |
| Lunch | Fresh seafood in Dapeng's fishing villages | Pick it from the tanks | Dapeng |  | new |
| Dinner | Seafood picked live from the tanks in Shekou | They cook it the way you ask | Shekou |  | reworded from "Seafood dinner in Shekou" |
| Dinner | Chaoshan beef hot pot in Futian | Fresh-cut beef, cooked for seconds | Futian |  | new |
| Dinner | Garlic grilled oysters at a late-night stall | Shenzhen's Shajing oysters are famous | Anywhere |  | new |
| Dinner | Steamed fish and greens in a Cantonese restaurant | Ginger, scallion and soy | Anywhere |  | new |
| Dinner | Spicy Hunan dishes, a Shenzhen favorite | Order the chili fish head | Anywhere |  | new |

## Cancún (14 sights, 17 meals)

**Areas:** Hotel Zone, Downtown, Isla Mujeres, Puerto Morelos, Chichén Itzá, Tulum

| Time | Sight | Note | Area | Style | Months | Changed |
| --- | --- | --- | --- | --- | --- | --- |
| Early morning | Sunrise swim at Playa Delfines |  | Hotel Zone | beaches |  |  |
| Morning | Day trip to Chichén Itzá (day trip) | Arrive early, before the tour buses | Chichén Itzá | history |  |  |
| Morning | Day trip to Tulum's ruins by the sea (day trip) | Pair it with a cenote swim | Tulum | history |  | new |
| Morning | Isla Mujeres by ferry |  | Isla Mujeres | beaches |  |  |
| Morning | Swim with whale sharks | From Holbox or Isla Mujeres | Isla Mujeres | nature | Jun, Jul, Aug, Sep |  |
| Late morning | Snorkel the reef at Puerto Morelos |  | Puerto Morelos | beaches |  |  |
| Late morning | Swim in a cenote near Puerto Morelos |  | Puerto Morelos | nature |  |  |
| Midday | Mercado 28's craft stalls |  | Downtown | cities |  | new |
| Afternoon | Snorkel the underwater museum, MUSA |  | Hotel Zone | beaches |  |  |
| Afternoon | El Rey ruins in the Hotel Zone |  | Hotel Zone | history |  |  |
| Afternoon | Mayan Museum of Cancún |  | Hotel Zone | history |  |  |
| Afternoon | Playa Norte on Isla Mujeres | Shallow, calm water | Isla Mujeres | beaches |  | new |
| Evening | Sunset on the lagoon side |  | Hotel Zone | beaches |  |  |
| Night | Live music on the Hotel Zone strip |  | Hotel Zone | cities |  |  |

| Meal | Pick | Note | Area | Months | Changed |
| --- | --- | --- | --- | --- | --- |
| Breakfast | Huevos motuleños at a Yucatecan café | Eggs, beans and salsa on tortillas | Anywhere |  | new |
| Breakfast | Chilaquiles verdes with a fried egg |  | Anywhere |  | new |
| Breakfast | Fresh fruit and a licuado at a juice stand | Papaya, mango and pineapple | Anywhere |  | new |
| Breakfast | Pan dulce and coffee at a Downtown panadería |  | Downtown |  | new |
| Lunch | Cochinita pibil tacos downtown | Sold until it runs out | Downtown |  | reworded from "Cochinita pibil lunch downtown" |
| Lunch | Fish tacos at a beachside stand | With a cold michelada | Anywhere |  | new |
| Lunch | Sopa de lima in a Yucatecan restaurant | Chicken soup with lime and tortilla | Anywhere |  | new |
| Lunch | Shrimp and octopus cóctel at a marisquería |  | Anywhere |  | new |
| Lunch | Ceviche and tostadas on a Hotel Zone terrace |  | Hotel Zone |  | new |
| Lunch | Tikin xic grilled fish on Isla Mujeres | Achiote-rubbed, cooked over coals | Isla Mujeres |  | new |
| Lunch | Yucatecan dishes at a hacienda near Chichén Itzá |  | Chichén Itzá |  | new |
| Dinner | Marquesitas and antojitos at Parque de las Palapas | Liveliest on weekend nights | Downtown |  | reworded from "Dinner at Parque de las Palapas" |
| Dinner | Panuchos and salbutes at a cenaduría | Topped with turkey, onion and avocado | Anywhere |  | new |
| Dinner | Tacos al pastor at a late-night taquería | With pineapple and salsa verde | Anywhere |  | new |
| Dinner | Poc chuc, citrus-marinated grilled pork | A Yucatecan classic | Anywhere |  | new |
| Dinner | Lobster at a lagoon-side Hotel Zone restaurant | Book a table for sunset | Hotel Zone |  | new |
| Dinner | Seafood on the waterfront in Puerto Morelos | By the leaning lighthouse | Puerto Morelos |  | new |

## Los Cabos (14 sights, 15 meals)

**Areas:** Cabo San Lucas, Tourist Corridor, San José del Cabo, Todos Santos, Cabo Pulmo

| Time | Sight | Note | Area | Style | Months | Changed |
| --- | --- | --- | --- | --- | --- | --- |
| Early morning | Sunrise walk on Medano Beach |  | Cabo San Lucas | beaches |  |  |
| Morning | Boat to El Arco and Lover's Beach |  | Cabo San Lucas | beaches |  |  |
| Morning | Snorkel at Chileno or Santa María Bay |  | Tourist Corridor | beaches |  |  |
| Late morning | San José del Cabo's old town and mission church |  | San José del Cabo | history |  |  |
| Late morning | Day trip to Cabo Pulmo's reef (day trip) | A protected reef, two hours away | Cabo Pulmo | nature |  |  |
| Midday | The Cabo San Lucas marina's boardwalk |  | Cabo San Lucas | cities |  | new |
| Afternoon | Whale watching boat | December to April | Cabo San Lucas | nature | Jan, Feb, Mar, Apr, Dec |  |
| Afternoon | Camel or ATV ride on the desert coast |  | Cabo San Lucas | nature |  |  |
| Afternoon | Beach afternoon at Playa Santa María |  | Tourist Corridor | beaches |  |  |
| Afternoon | Todos Santos' galleries and old town | An hour north | Todos Santos | cities |  |  |
| Afternoon | Kayak and birdwatch in San José's estuary |  | San José del Cabo | nature |  | new |
| Evening | Sunset sail around Land's End |  | Cabo San Lucas | beaches |  |  |
| Evening | ⚑ Art Walk in San José del Cabo | On Thursday evenings | San José del Cabo | cities | Jan, Feb, Mar, Apr, May, Jun, Nov, Dec |  |
| Night | Bars and clubs in downtown Cabo San Lucas |  | Cabo San Lucas | cities |  | new |

| Meal | Pick | Note | Area | Months | Changed |
| --- | --- | --- | --- | --- | --- |
| Breakfast | Machaca with eggs and flour tortillas | Shredded dried beef, a northern staple | Anywhere |  | new |
| Breakfast | Chilaquiles with eggs and beans |  | Anywhere |  | new |
| Breakfast | Huevos rancheros at a local café |  | Anywhere |  | new |
| Breakfast | Coffee and pastries by San José's plaza |  | San José del Cabo |  | new |
| Lunch | Fish tacos at a beach stand | Battered, with cabbage and crema | Anywhere |  | reworded from "Fish tacos lunch" |
| Lunch | Ceviche and aguachile at a marisquería |  | Anywhere |  | new |
| Lunch | Baked chocolate clams, a Baja specialty |  | Anywhere |  | new |
| Lunch | Ceviche at a Medano Beach club | Under an umbrella on the sand | Cabo San Lucas |  | new |
| Lunch | Organic farm cafés in Todos Santos |  | Todos Santos |  | new |
| Lunch | Fish at a palapa in Cabo Pulmo village |  | Cabo Pulmo |  | new |
| Dinner | Seafood on the Cabo San Lucas marina | Pick a table by the boats | Cabo San Lucas |  | reworded from "Dinner and nightlife in Cabo San Lucas" |
| Dinner | Pescado zarandeado, grilled butterflied fish | Shared, with warm tortillas | Anywhere |  | new |
| Dinner | Tacos al pastor at a late-night taquería |  | Anywhere |  | new |
| Dinner | Carne asada tacos at a street stand | With grilled onions and salsa | Anywhere |  | new |
| Dinner | Lobster in a San José del Cabo courtyard | Busy on Art Walk nights | San José del Cabo |  | new |

## Puerto Vallarta (15 sights, 16 meals)

**Areas:** El Centro, Romantic Zone, South Shore, Yelapa, Sayulita

| Time | Sight | Note | Area | Style | Months | Changed |
| --- | --- | --- | --- | --- | --- | --- |
| Early morning | Malecón sunrise walk |  | El Centro | cities |  |  |
| Morning | Boat to Yelapa and its waterfall (day trip) | Water taxis leave from Los Muertos Pier | Yelapa | nature |  |  |
| Morning | Day trip to Sayulita's surf town (day trip) | About an hour north | Sayulita | beaches |  | new |
| Morning | Snorkel at Los Arcos |  | South Shore | beaches |  |  |
| Morning | Hike up to the Cerro de la Cruz lookout | Go early, before the heat | El Centro | nature |  | new |
| Late morning | Vallarta Botanical Garden |  | South Shore | nature |  |  |
| Late morning | Zip-lining in the Sierra Madre |  | South Shore | nature |  |  |
| Midday | Isla Río Cuale's craft market |  | El Centro | cities |  | new |
| Afternoon | Old town and the Church of Guadalupe |  | El Centro | history |  |  |
| Afternoon | The Romantic Zone's galleries |  | Romantic Zone | cities |  |  |
| Afternoon | Las Caletas or Majahuitas beaches by boat |  | South Shore | beaches |  |  |
| Afternoon | Whale watching in Banderas Bay | December to March | Romantic Zone | nature | Jan, Feb, Mar, Dec |  |
| Evening | Sunset on the Malecón |  | El Centro | cities |  |  |
| Evening | Sunset from the Los Muertos Pier |  | Romantic Zone | cities |  | new |
| Night | Bars and live music on Calle Olas Altas |  | Romantic Zone | cities |  | new |

| Meal | Pick | Note | Area | Months | Changed |
| --- | --- | --- | --- | --- | --- |
| Breakfast | Chilaquiles rojos with a fried egg |  | Anywhere |  | new |
| Breakfast | Huevos rancheros with fresh tortillas |  | Anywhere |  | new |
| Breakfast | Fresh fruit and juice from a street stand | With lime and chili | Anywhere |  | new |
| Breakfast | Café de olla and pan dulce in the Romantic Zone |  | Romantic Zone |  | new |
| Lunch | Fish on a stick on Playa Los Muertos | Pescado embarado, grilled on the sand | Romantic Zone |  | reworded from "Lunch on Playa Los Muertos" |
| Lunch | Ceviche tostadas at a marisquería |  | Anywhere |  | new |
| Lunch | Birria at a local fonda | Jalisco's spiced stew | Anywhere |  | new |
| Lunch | Tortas ahogadas, a Jalisco favorite | Drowned in tomato and chili sauce | Anywhere |  | new |
| Lunch | Market stalls by the Río Cuale | Pozole and tamales | El Centro |  | new |
| Lunch | Grilled fish on the beach in Yelapa | Save room for the pie sold on the sand | Yelapa |  | new |
| Lunch | Fish tacos off Sayulita's plaza |  | Sayulita |  | new |
| Dinner | Tacos al pastor at a Romantic Zone street stand |  | Romantic Zone |  | reworded from "Street tacos in the Romantic Zone" |
| Dinner | Seafood and live music by the Río Cuale |  | El Centro |  | reworded from "Dinner and music by the river" |
| Dinner | Pescado zarandeado at a beach restaurant | Butterflied fish grilled over coals | Anywhere |  | new |
| Dinner | Pozole rojo at a neighborhood fonda |  | Anywhere |  | new |
| Dinner | Molcajete, a sizzling stone bowl of meats |  | Anywhere |  | new |

## Honolulu (14 sights, 16 meals)

**Areas:** Waikiki, Ala Moana, Downtown, Pearl Harbor, Manoa, Kalihi, East Oahu, North Shore

| Time | Sight | Note | Area | Style | Months | Changed |
| --- | --- | --- | --- | --- | --- | --- |
| Early morning | Diamond Head crater hike at sunrise | Reserve an entry time ahead | Waikiki | nature |  |  |
| Early morning | Sunrise on the Makapuu Point Lighthouse trail |  | East Oahu | nature |  | new |
| Morning | ⚑ Snorkel Hanauma Bay | Reserve a time ahead | East Oahu | beaches |  |  |
| Morning | Pearl Harbor and the USS Arizona Memorial | Book the free memorial tickets ahead | Pearl Harbor | history |  |  |
| Late morning | Surf lesson at Waikiki |  | Waikiki | beaches |  |  |
| Late morning | Iolani Palace |  | Downtown | history |  |  |
| Midday | Chinatown's lei stands and markets |  | Downtown | cities |  | new |
| Afternoon | North Shore beaches and shrimp trucks |  | North Shore | beaches |  |  |
| Afternoon | Manoa Falls trail |  | Manoa | nature |  |  |
| Afternoon | Bishop Museum |  | Kalihi | history |  |  |
| Afternoon | Big-wave watching on the North Shore |  | North Shore | beaches | Jan, Feb, Nov, Dec |  |
| Evening | Sunset at Ala Moana Beach Park |  | Ala Moana | beaches |  |  |
| Evening | Sunset sail off Waikiki Beach | Catamarans launch from the sand | Waikiki | beaches |  | new |
| Night | Live Hawaiian music in Waikiki |  | Waikiki | cities |  |  |

| Meal | Pick | Note | Area | Months | Changed |
| --- | --- | --- | --- | --- | --- |
| Breakfast | Loco moco at a local diner | Rice, a burger patty, egg and gravy | Anywhere |  | new |
| Breakfast | Malasadas from a Portuguese bakery | Sugar-dusted and still warm | Anywhere |  | new |
| Breakfast | Spam musubi from a corner store | A local grab-and-go favorite | Anywhere |  | new |
| Breakfast | Acai bowl at a juice bar | Topped with fruit and granola | Anywhere |  | new |
| Breakfast | Macadamia nut pancakes at a Waikiki café | Try the coconut syrup | Waikiki |  | new |
| Lunch | Poke bowls and mixed plates at a local spot | Two scoops rice and mac salad | Anywhere |  | reworded from "Poke and plate lunch" |
| Lunch | Kalua pork and lau lau at a Hawaiian food spot | With poi on the side | Anywhere |  | new |
| Lunch | Saimin at a neighborhood noodle shop | Hawaii's own noodle soup | Anywhere |  | new |
| Lunch | Fresh fish plates on a Waikiki beachfront lanai | Ask for the catch of the day | Waikiki |  | new |
| Lunch | Garlic shrimp from a North Shore truck | In Haleiwa or Kahuku | North Shore |  | new |
| Lunch | Dim sum in a Chinatown restaurant |  | Downtown |  | new |
| Dinner | A luau feast with hula and fire dancing | Kalua pig cooked in an imu oven | Waikiki |  | reworded from "Luau dinner with hula" |
| Dinner | Furikake-crusted ahi at a local restaurant |  | Anywhere |  | new |
| Dinner | Korean barbecue, a Honolulu favorite |  | Anywhere |  | new |
| Dinner | Small plates at a Japanese izakaya | Order a few dishes to share | Anywhere |  | new |
| Dinner | Ramen in a Waikiki noodle shop |  | Waikiki |  | new |

## Bali (15 sights, 16 meals)

**Areas:** Ubud, Kintamani, Uluwatu, Jimbaran, Canggu, Seminyak, Tanah Lot, Nusa Penida

| Time | Sight | Note | Area | Style | Months | Changed |
| --- | --- | --- | --- | --- | --- | --- |
| Early morning | Sunrise trek up Mount Batur | Pickups around 2 a.m. | Kintamani | nature |  |  |
| Early morning | Jimbaran's fish market at dawn |  | Jimbaran | food |  | new |
| Morning | Tegallalang's rice terraces |  | Ubud | nature |  |  |
| Morning | Ubud's Monkey Forest |  | Ubud | nature |  |  |
| Morning | Day trip to Nusa Penida's cliffs (day trip) | Fast boats leave from Sanur | Nusa Penida | nature |  | new |
| Late morning | Tirta Empul's holy springs |  | Ubud | history |  |  |
| Late morning | Ubud Palace and market |  | Ubud | history |  |  |
| Afternoon | Surf lesson at Kuta or Canggu |  | Canggu | beaches |  |  |
| Afternoon | Uluwatu Temple on its cliff |  | Uluwatu | history |  |  |
| Afternoon | Padang Padang Beach below the cliffs |  | Uluwatu | beaches |  | new |
| Afternoon | Spa afternoon in Ubud |  | Ubud | cities |  |  |
| Afternoon | Campuhan Ridge Walk | Cooler late in the day | Ubud | nature |  | new |
| Evening | Kecak fire dance at Uluwatu |  | Uluwatu | history |  |  |
| Evening | Sunset at Tanah Lot temple |  | Tanah Lot | history |  |  |
| Evening | Sunset at a Seminyak beach club |  | Seminyak | beaches |  | new |

| Meal | Pick | Note | Area | Months | Changed |
| --- | --- | --- | --- | --- | --- |
| Breakfast | Nasi goreng with a fried egg at a warung |  | Anywhere |  | new |
| Breakfast | Black rice pudding with coconut milk | Bubuh injin, a Balinese classic | Anywhere |  | new |
| Breakfast | Bubur ayam, chicken rice porridge |  | Anywhere |  | new |
| Breakfast | Smoothie bowl at a Canggu café | Dragon fruit and coconut | Canggu |  | new |
| Lunch | Babi guling, roast suckling pig, in Ubud | Go early, before it sells out | Ubud |  | reworded from "Babi guling or nasi campur lunch" |
| Lunch | Nasi campur at a local warung | Rice with a little of everything | Anywhere |  | new |
| Lunch | Mie goreng, fried noodles at a warung |  | Anywhere |  | new |
| Lunch | Sate lilit, minced fish on lemongrass sticks | A Balinese specialty | Anywhere |  | new |
| Lunch | Fresh fish at a cliff-top warung in Uluwatu |  | Uluwatu |  | new |
| Lunch | Grilled fish at a Nusa Penida beach warung |  | Nusa Penida |  | new |
| Dinner | Grilled seafood on the sand at Jimbaran Beach | Pick your fish, watch the sunset | Jimbaran |  | reworded from "Seafood dinner on Jimbaran Beach" |
| Dinner | Crispy duck overlooking Ubud's rice fields | Bebek goreng with sambal matah | Ubud |  | new |
| Dinner | Ayam betutu, spiced Balinese chicken |  | Anywhere |  | new |
| Dinner | Satay and martabak at a night market |  | Anywhere |  | new |
| Dinner | Pepes ikan, fish steamed in banana leaf |  | Anywhere |  | new |
| Dinner | Modern Indonesian dishes in Seminyak | Book ahead on weekends | Seminyak |  | new |

## Phuket (15 sights, 15 meals)

**Areas:** Phuket Town, Patong, Kata, Chalong, Rawai, Thalang, Phi Phi Islands, Phang Nga Bay

| Time | Sight | Note | Area | Style | Months | Changed |
| --- | --- | --- | --- | --- | --- | --- |
| Early morning | The Big Buddha at sunrise |  | Chalong | history |  |  |
| Morning | Boat to the Phi Phi Islands (day trip) | Leave early, before the crowds | Phi Phi Islands | beaches |  |  |
| Morning | Phang Nga Bay and James Bond Island (day trip) |  | Phang Nga Bay | nature |  |  |
| Morning | Swim at Nai Harn Beach |  | Rawai | beaches |  | new |
| Late morning | Old Phuket Town's Sino-Portuguese streets |  | Phuket Town | history |  |  |
| Late morning | Snorkel at Coral Island | Longtails leave from Rawai Beach | Rawai | beaches |  |  |
| Midday | Phuket Thaihua Museum | The island's Chinese and tin-mining past | Phuket Town | history |  | new |
| Afternoon | Kata or Karon Beach afternoon |  | Kata | beaches |  |  |
| Afternoon | An elephant sanctuary with no riding |  | Thalang | nature |  |  |
| Afternoon | Wat Chalong temple |  | Chalong | history |  |  |
| Afternoon | Freedom Beach by longtail from Patong |  | Patong | beaches |  | new |
| Afternoon | Khao Rang Hill's view over Phuket Town |  | Phuket Town | cities |  | new |
| Evening | Sunset at Promthep Cape |  | Rawai | nature |  |  |
| Evening | ⚑ Phuket Weekend Night Market | Saturday and Sunday evenings | Phuket Town | food |  |  |
| Night | Bangla Road's nightlife in Patong |  | Patong | cities |  |  |

| Meal | Pick | Note | Area | Months | Changed |
| --- | --- | --- | --- | --- | --- |
| Breakfast | Dim sum in a Phuket Town tea shop | Phuket's Hokkien-style morning dim sum | Phuket Town |  | new |
| Breakfast | Khanom jeen with curry | Rice noodles, a Phuket morning favorite | Anywhere |  | new |
| Breakfast | Roti with curry or condensed milk | From a Muslim roti stall | Anywhere |  | new |
| Breakfast | Jok, rice porridge with pork and egg | Add ginger and white pepper | Anywhere |  | new |
| Lunch | Pad thai and som tam at a beach shack |  | Anywhere |  | reworded from "Thai lunch at a beach shack" |
| Lunch | Mee hokkien, Phuket's yellow noodles | Stir-fried or in soup | Phuket Town |  | new |
| Lunch | Khao man gai, Hainanese chicken rice |  | Anywhere |  | new |
| Lunch | Gaeng som, a sour southern fish curry | Ask for it mild if you're unsure | Anywhere |  | new |
| Lunch | Seafood from Rawai's market stalls | Buy it, then have it cooked next door | Rawai |  | new |
| Lunch | Thai dishes at a Ton Sai Bay restaurant | On Phi Phi Don | Phi Phi Islands |  | new |
| Dinner | Moo hong at a Phuket Town restaurant | Braised pork belly, a Phuket dish | Phuket Town |  | new |
| Dinner | Seafood by the water at Chalong Pier |  | Chalong |  | new |
| Dinner | Tom yum goong at a local restaurant | Spicy and sour prawn soup | Anywhere |  | new |
| Dinner | Gai yang and som tam, Isaan style | Grilled chicken with papaya salad | Anywhere |  | new |
| Dinner | Massaman curry at a family-run restaurant |  | Anywhere |  | new |

## Rio de Janeiro (15 sights, 15 meals)

**Areas:** Copacabana, Ipanema, Urca, Tijuca National Park, Jardim Botânico, Lapa, Santa Teresa, Centro

| Time | Sight | Note | Area | Style | Months | Changed |
| --- | --- | --- | --- | --- | --- | --- |
| Early morning | Sunrise at Arpoador rock |  | Ipanema | beaches |  |  |
| Morning | Christ the Redeemer by the cog train | Early trains are the least crowded | Tijuca National Park | history |  |  |
| Morning | Botanical Garden |  | Jardim Botânico | nature |  |  |
| Late morning | Tijuca Forest's waterfalls |  | Tijuca National Park | nature |  |  |
| Late morning | Selarón Steps and Lapa |  | Lapa | cities |  |  |
| Midday | Copacabana Fort's museum and sea views |  | Copacabana | history |  | new |
| Afternoon | Copacabana and Ipanema beaches |  | Copacabana | beaches |  |  |
| Afternoon | Sugarloaf Mountain cable car |  | Urca | cities |  |  |
| Afternoon | Santa Teresa's tram and studios |  | Santa Teresa | cities |  |  |
| Afternoon | Parque Lage's mansion and gardens |  | Jardim Botânico | nature |  | new |
| Afternoon | Museum of Tomorrow on the waterfront |  | Centro | cities |  | new |
| Evening | Sunset from Sugarloaf |  | Urca | cities |  |  |
| Evening | Caipirinhas at a Copacabana beach kiosk at dusk |  | Copacabana | cities |  | new |
| Night | Samba in Lapa |  | Lapa | cities |  |  |
| Night | Carnival parade at the Sambadrome |  | Centro | cities | Feb, Mar |  |

| Meal | Pick | Note | Area | Months | Changed |
| --- | --- | --- | --- | --- | --- |
| Breakfast | Pão de queijo and a cafezinho at a padaria | Cheese bread and strong coffee | Anywhere |  | new |
| Breakfast | Açaí na tigela at a juice bar | With granola and banana | Anywhere |  | new |
| Breakfast | Fresh juice and a misto quente at a lanchonete | A toasted ham and cheese sandwich | Anywhere |  | new |
| Breakfast | Coffee and pastries at an Ipanema bakery |  | Ipanema |  | new |
| Lunch | Feijoada with caipirinhas at a boteco | Traditionally on Saturdays | Anywhere |  | reworded from "Feijoada lunch" |
| Lunch | Prato feito at a lanchonete | Rice, beans, meat and salad | Anywhere |  | new |
| Lunch | Pastéis and sugarcane juice at a street market | Fried pastries, fresh caldo de cana | Anywhere |  | new |
| Lunch | Moqueca at a Copacabana restaurant | Fish stewed in coconut milk | Copacabana |  | new |
| Lunch | Confeitaria Colombo's Belle Époque tea room | Open since 1894 | Centro |  | new |
| Dinner | Grilled meats at a rodízio churrascaria | Flip your card to green for more | Anywhere |  | reworded from "Churrascaria dinner" |
| Dinner | Galeto, spit-roasted young chicken | At a galeteria counter | Anywhere |  | new |
| Dinner | Bobó de camarão, shrimp in cassava cream |  | Anywhere |  | new |
| Dinner | Chopp and petiscos at a Copacabana boteco | Share bolinhos de bacalhau | Copacabana |  | new |
| Dinner | Beer and bolinhos on the Urca sea wall | Locals sit on the wall at sunset | Urca |  | new |
| Dinner | Petiscos at a Lapa bar before the samba |  | Lapa |  | new |

## Sydney (14 sights, 17 meals)

**Areas:** Circular Quay, The Rocks, Bondi, Manly, Mosman, Watsons Bay, Darling Harbour, Blue Mountains

| Time | Sight | Note | Area | Style | Months | Changed |
| --- | --- | --- | --- | --- | --- | --- |
| Early morning | Bondi to Coogee coastal walk at sunrise |  | Bondi | nature |  |  |
| Morning | Sydney Opera House tour |  | Circular Quay | cities |  |  |
| Morning | Royal Botanic Garden to Mrs Macquarie's Chair |  | Circular Quay | nature |  |  |
| Morning | Day trip to the Blue Mountains (day trip) | Trains run from Central to Katoomba | Blue Mountains | nature |  |  |
| Late morning | The Rocks' laneways and markets | The market runs on weekends | The Rocks | history |  |  |
| Late morning | Ferry to Manly |  | Manly | beaches |  |  |
| Afternoon | Swim at Bondi Beach | Swim between the flags | Bondi | beaches |  |  |
| Afternoon | Taronga Zoo by ferry |  | Mosman | nature |  |  |
| Afternoon | Art Gallery of New South Wales |  | Circular Quay | cities |  |  |
| Afternoon | The Gap's cliff walk at Watsons Bay |  | Watsons Bay | nature |  | new |
| Afternoon | Australian National Maritime Museum |  | Darling Harbour | history |  | new |
| Evening | Harbour Bridge climb at dusk |  | The Rocks | cities |  |  |
| Evening | ⚑ New Year's Eve fireworks on the harbour |  | Circular Quay | cities | Dec |  |
| Night | A show at the Sydney Opera House |  | Circular Quay | cities |  |  |

| Meal | Pick | Note | Area | Months | Changed |
| --- | --- | --- | --- | --- | --- |
| Breakfast | Smashed avocado on toast at a café | Order a flat white with it | Anywhere |  | new |
| Breakfast | Bacon and egg roll at a corner café | With barbecue sauce | Anywhere |  | new |
| Breakfast | Bircher muesli and a flat white |  | Anywhere |  | new |
| Breakfast | Ricotta hotcakes at a Bondi café |  | Bondi |  | new |
| Lunch | Fish and chips on the sand at Watsons Bay | Guard them from the seagulls | Watsons Bay |  | reworded from "Fish and chips at Watsons Bay" |
| Lunch | A meat pie from a corner bakery | With tomato sauce | Anywhere |  | new |
| Lunch | Banh mi from a Vietnamese bakery |  | Anywhere |  | new |
| Lunch | Sushi hand rolls from a Japanese takeaway |  | Anywhere |  | new |
| Lunch | Harbour-side plates under the Opera House | Sit by the water | Circular Quay |  | new |
| Lunch | Sydney rock oysters at the Sydney Fish Market |  | Darling Harbour |  | new |
| Lunch | Pies and cafés on Katoomba's main street |  | Blue Mountains |  | new |
| Dinner | Seafood by the water at Darling Harbour |  | Darling Harbour |  | reworded from "Dinner at Darling Harbour" |
| Dinner | Modern Australian with an Opera House view | Book ahead for a window table | Circular Quay |  | new |
| Dinner | Pub classics in one of The Rocks' old pubs | Some date from the 1840s | The Rocks |  | new |
| Dinner | Chicken parmigiana at a corner pub |  | Anywhere |  | new |
| Dinner | Thai curries and noodles at a local Thai spot | Sydney's Thai food is a local favorite | Anywhere |  | new |
| Dinner | Grilled barramundi at a seafood restaurant |  | Anywhere |  | new |

## Barcelona (16 sights, 17 meals)

**Areas:** El Born, Gothic Quarter, El Raval, Barceloneta, Eixample, Gràcia, Montjuïc, Montserrat

| Time | Sight | Note | Area | Style | Months | Changed |
| --- | --- | --- | --- | --- | --- | --- |
| Early morning | Barceloneta beach at sunrise |  | Barceloneta | beaches |  |  |
| Morning | Sagrada Família | Book ahead | Eixample | history |  |  |
| Morning | Day trip to Montserrat's mountain monastery (day trip) | Trains leave from Plaça d'Espanya | Montserrat | history |  | new |
| Late morning | Park Güell | Book a timed ticket | Gràcia | history |  |  |
| Late morning | The Gothic Quarter and the cathedral |  | Gothic Quarter | history |  |  |
| Late morning | Palau de la Música Catalana tour |  | El Born | history |  | new |
| Midday | Santa Maria del Mar basilica |  | El Born | history |  | new |
| Midday | Palau Güell, Gaudí's early mansion |  | El Raval | history |  | new |
| Afternoon | Casa Batlló and Passeig de Gràcia |  | Eixample | cities |  |  |
| Afternoon | La Pedrera's rooftop chimneys |  | Eixample | cities |  | new |
| Afternoon | Picasso Museum |  | El Born | cities |  |  |
| Afternoon | Montjuïc's castle and gardens |  | Montjuïc | nature |  |  |
| Evening | ⚑ Sunset from the Bunkers del Carmel |  | Gràcia | cities |  |  |
| Evening | ⚑ The Magic Fountain of Montjuïc |  | Montjuïc | cities |  |  |
| Night | A flamenco show near Plaça Reial |  | Gothic Quarter | cities |  | new |
| Night | Cocktail bars round El Born's Passeig del Born |  | El Born | cities |  | new |

| Meal | Pick | Note | Area | Months | Changed |
| --- | --- | --- | --- | --- | --- |
| Breakfast | Fresh juice and a counter-bar plate at La Boqueria | Go early, before the crowds | El Raval |  | reworded from "Breakfast at La Boqueria" |
| Breakfast | Pa amb tomàquet and a cortado at a bar | Bread rubbed with tomato and oil | Anywhere |  | new |
| Breakfast | Café con leche and a croissant at a forn |  | Anywhere |  | new |
| Breakfast | A slice of tortilla de patatas at a bar |  | Anywhere |  | new |
| Breakfast | Churros and thick hot chocolate on Carrer de Petritxol | At one of its old granjas | Gothic Quarter |  | new |
| Lunch | Tapas and vermouth in El Born | Patatas bravas and bombas | El Born |  | reworded from "Tapas lunch in El Born" |
| Lunch | Menú del día at a neighborhood restaurant | Three courses with wine or water | Anywhere |  | new |
| Lunch | Bocadillo de jamón at a bar |  | Anywhere |  | new |
| Lunch | Fideuà, noodles cooked like a paella | With allioli | Anywhere |  | new |
| Lunch | Paella or arròs negre by the sea in Barceloneta | Locals eat rice dishes at midday | Barceloneta |  | new |
| Lunch | Pintxos along Carrer de Blai, below Montjuïc |  | Montjuïc |  | new |
| Dinner | Cava and late tapas in Gràcia's squares | Locals eat after 9 p.m. | Gràcia |  | reworded from "Late dinner and cava in Gràcia" |
| Dinner | Catalan dishes at an El Born taverna | Try botifarra with white beans | El Born |  | new |
| Dinner | Pintxos at a Basque bar | You pay by the toothpicks | Anywhere |  | new |
| Dinner | Suquet de peix, Catalan fish stew |  | Anywhere |  | new |
| Dinner | Croquetas and jamón at a tapas bar |  | Anywhere |  | new |
| Dinner | Calçots with romesco sauce | Grilled spring onions, in season | Anywhere | Jan, Feb, Mar | new |

## Lisbon (14 sights, 16 meals)

**Areas:** Alfama, Baixa, Chiado, Bairro Alto, Cais do Sodré, Belém, Alcântara, Parque das Nações, Sintra

| Time | Sight | Note | Area | Style | Months | Changed |
| --- | --- | --- | --- | --- | --- | --- |
| Early morning | Sunrise at Miradouro da Senhora do Monte |  | Alfama | cities |  |  |
| Morning | Jerónimos Monastery |  | Belém | history |  |  |
| Morning | Day trip to Sintra's palaces (day trip) | Trains from Rossio station | Sintra | history |  |  |
| Late morning | Belém Tower |  | Belém | history |  |  |
| Late morning | São Jorge Castle |  | Alfama | history |  |  |
| Midday | Praça do Comércio and the Rua Augusta Arch |  | Baixa | history |  | new |
| Afternoon | Tram 28 through Alfama |  | Alfama | cities |  |  |
| Afternoon | Chiado's cafés and the Bertrand bookshop | The world's oldest working bookshop | Chiado | cities |  | new |
| Afternoon | LX Factory's shops and cafés |  | Alcântara | cities |  |  |
| Afternoon | Oceanário de Lisboa |  | Parque das Nações | nature |  |  |
| Evening | Sunset at Miradouro de Santa Catarina |  | Bairro Alto | cities |  |  |
| Night | Bairro Alto's bars |  | Bairro Alto | cities |  |  |
| Night | Pink Street's bars |  | Cais do Sodré | cities |  | new |
| Night | ⚑ Santo António festival in the streets |  | Alfama | cities | Jun |  |

| Meal | Pick | Note | Area | Months | Changed |
| --- | --- | --- | --- | --- | --- |
| Breakfast | Pastéis de nata in Belém | Warm, with cinnamon | Belém |  |  |
| Breakfast | A galão and a tosta mista at a pastelaria | Milky coffee and a toasted sandwich | Anywhere |  | new |
| Breakfast | Torradas and a meia de leite at a café | Thick buttered toast | Anywhere |  | new |
| Breakfast | A bica and a bolo de arroz at the counter | The bica is Lisbon's espresso | Anywhere |  | new |
| Lunch | Time Out Market's food stalls | Under the old Ribeira market roof | Cais do Sodré |  | reworded from "Lunch at the Time Out Market" |
| Lunch | Bifanas at a tasca in Baixa | Pork in a roll, with mustard | Baixa |  | new |
| Lunch | Bacalhau à Brás at an Alfama tasca | Salt cod with eggs and fine fries | Alfama |  | new |
| Lunch | Prato do dia at a neighborhood tasca | The day's dish, chalked on a board | Anywhere |  | new |
| Lunch | Prego no pão, a garlicky steak sandwich |  | Anywhere |  | new |
| Lunch | Frango piri-piri at a churrasqueira | Grilled chicken, hot sauce on the side | Anywhere |  | new |
| Lunch | Grilled sardines on bread | In season through the summer | Anywhere | Jun, Jul, Aug, Sep | new |
| Dinner | Fado and petiscos in an Alfama tavern | Book ahead on weekends | Alfama |  | reworded from "Fado dinner in Alfama" |
| Dinner | Shellfish and beer at a cervejaria | End with a prego, as locals do | Anywhere |  | new |
| Dinner | Polvo à lagareiro, roast octopus in olive oil |  | Anywhere |  | new |
| Dinner | Arroz de marisco, seafood rice for two |  | Anywhere |  | new |
| Dinner | Petiscos in Bairro Alto before the bars |  | Bairro Alto |  | new |

## Vancouver (15 sights, 17 meals)

**Areas:** North Vancouver, Stanley Park, Gastown, Granville Island, Kitsilano, UBC, Mount Pleasant, Whistler

| Time | Sight | Note | Area | Style | Months | Changed |
| --- | --- | --- | --- | --- | --- | --- |
| Early morning | Stanley Park seawall at sunrise |  | Stanley Park | nature |  |  |
| Morning | Granville Island Public Market |  | Granville Island | food |  |  |
| Morning | Capilano Suspension Bridge |  | North Vancouver | nature |  |  |
| Morning | Day trip to Whistler on the Sea-to-Sky Highway (day trip) | Two hours north by car or bus | Whistler | nature |  | new |
| Late morning | Museum of Anthropology at UBC |  | UBC | history |  |  |
| Late morning | Gastown's cobbled streets |  | Gastown | history |  |  |
| Midday | Lonsdale Quay market by SeaBus | The crossing takes about 12 minutes | North Vancouver | cities |  | new |
| Afternoon | Kayak False Creek |  | Granville Island | nature |  |  |
| Afternoon | Grouse Mountain gondola |  | North Vancouver | nature |  |  |
| Afternoon | Kitsilano Beach |  | Kitsilano | beaches |  |  |
| Afternoon | Stanley Park's totem poles at Brockton Point |  | Stanley Park | history |  | new |
| Afternoon | Skiing at Whistler or Grouse |  | North Vancouver | snow | Jan, Feb, Mar, Dec |  |
| Evening | Sunset at English Bay |  | Stanley Park | beaches |  |  |
| Night | Craft beer in Brewery Creek |  | Mount Pleasant | food |  |  |
| Night | Gastown's cocktail bars |  | Gastown | cities |  | new |

| Meal | Pick | Note | Area | Months | Changed |
| --- | --- | --- | --- | --- | --- |
| Breakfast | Eggs Benedict at a neighborhood café |  | Anywhere |  | new |
| Breakfast | A flat white and a pastry at a local roaster |  | Anywhere |  | new |
| Breakfast | Dim sum in a Cantonese restaurant | Some of the best outside Asia | Anywhere |  | new |
| Breakfast | Bakeries and coffee in the Granville Island market |  | Granville Island |  | new |
| Lunch | Sushi at a neighborhood sushi bar | Try a BC roll, with salmon skin | Anywhere |  | reworded from "Sushi lunch downtown" |
| Lunch | Pho at a Vietnamese noodle shop |  | Anywhere |  | new |
| Lunch | Ramen at a noodle bar | Best on a rainy day | Anywhere |  | new |
| Lunch | Fish and chips at Lonsdale Quay's market |  | North Vancouver |  | new |
| Lunch | Food stalls in the Granville Island market | Eat outside by the water | Granville Island |  | new |
| Lunch | Burgers and poutine in Whistler Village |  | Whistler |  | new |
| Dinner | Small plates and bistros on Main Street | Mount Pleasant's busy strip | Mount Pleasant |  | reworded from "Dinner in Chinatown or on Main Street" |
| Dinner | Wild BC salmon at a seafood restaurant | Ask for the wild catch | Anywhere |  | new |
| Dinner | Small plates at a Japanese izakaya |  | Anywhere |  | new |
| Dinner | Butter chicken and naan at a Punjabi restaurant |  | Anywhere |  | new |
| Dinner | City lights from a Grouse Mountain restaurant |  | North Vancouver |  | new |
| Dinner | A Gastown gastropub on Water Street |  | Gastown |  | new |
| Dinner | Spot prawns in season | BC's short spring catch | Anywhere | May, Jun | new |

## Reykjavík (16 sights, 15 meals)

**Areas:** Downtown, Old Harbour, Kópavogur, Reykjanes, Golden Circle, South Coast

| Time | Sight | Note | Area | Style | Months | Changed |
| --- | --- | --- | --- | --- | --- | --- |
| Morning | Hallgrímskirkja's tower views |  | Downtown | cities |  |  |
| Morning | Golden Circle day trip (day trip) | Þingvellir, Geysir and Gullfoss | Golden Circle | nature |  |  |
| Morning | South Coast day trip to Skógafoss and Reynisfjara (day trip) | Keep well back from the waves | South Coast | nature |  | new |
| Morning | ⚑ Blue Lagoon soak | Book a time ahead | Reykjanes | nature |  |  |
| Late morning | Harpa concert hall and the harbour |  | Old Harbour | cities |  |  |
| Late morning | Whale watching from the Old Harbour |  | Old Harbour | nature |  |  |
| Midday | Tjörnin pond and City Hall |  | Downtown | cities |  | new |
| Afternoon | National Museum of Iceland |  | Downtown | history |  |  |
| Afternoon | The Settlement Exhibition's Viking-age longhouse |  | Downtown | history |  | new |
| Afternoon | Sky Lagoon by the sea |  | Kópavogur | nature |  |  |
| Afternoon | Reykjanes Peninsula's lava fields |  | Reykjanes | nature |  |  |
| Evening | Geothermal pool at dusk with locals |  | Downtown | nature |  |  |
| Evening | A concert at Harpa |  | Old Harbour | cities |  | new |
| Night | Northern lights tour | September to April | Downtown | nature | Jan, Feb, Mar, Apr, Sep, Oct, Nov, Dec |  |
| Night | Midnight sun walk by the Sun Voyager |  | Downtown | nature | Jun, Jul |  |
| Night | Laugavegur's cafés and bars |  | Downtown | cities |  |  |

| Meal | Pick | Note | Area | Months | Changed |
| --- | --- | --- | --- | --- | --- |
| Breakfast | Skyr with berries at a café | Iceland's thick, tangy dairy | Anywhere |  | new |
| Breakfast | Kleinur and coffee at a bakery | Twisted Icelandic doughnuts | Anywhere |  | new |
| Breakfast | Dark rye bread with smoked trout at a café |  | Anywhere |  | new |
| Breakfast | Snúður cinnamon rolls at a Downtown bakery | Iced and generous | Downtown |  | new |
| Lunch | A hot dog from Bæjarins Beztu Pylsur | Order one with everything | Downtown |  | reworded from "Lamb soup or a hot dog for lunch" |
| Lunch | Kjötsúpa, Icelandic lamb soup | Hearty on a cold day | Anywhere |  | new |
| Lunch | Plokkfiskur, a fish and potato stew | With buttered rye bread | Anywhere |  | new |
| Lunch | Humarsúpa, a creamy langoustine soup |  | Anywhere |  | new |
| Lunch | Fish and chips by the Old Harbour |  | Old Harbour |  | new |
| Lunch | Tomato soup in a Golden Circle greenhouse |  | Golden Circle |  | new |
| Dinner | Fish of the day at an Old Harbour restaurant | Often Arctic char or cod | Old Harbour |  | reworded from "Seafood dinner at the harbour" |
| Dinner | Roast Icelandic lamb in a Downtown bistro |  | Downtown |  | new |
| Dinner | Pan-fried Arctic char at a bistro |  | Anywhere |  | new |
| Dinner | Cod with potatoes and browned butter |  | Anywhere |  | new |
| Dinner | A burger at a Reykjavík burger joint |  | Anywhere |  | new |

## Queenstown (15 sights, 16 meals)

**Areas:** Town Centre, Arthurs Point, Gibbston, Arrowtown, Coronet Peak, Milford Sound, Glenorchy

| Time | Sight | Note | Area | Style | Months | Changed |
| --- | --- | --- | --- | --- | --- | --- |
| Early morning | Sunrise over Lake Wakatipu |  | Town Centre | nature |  |  |
| Morning | ⚑ Day trip to Milford Sound (day trip) |  | Milford Sound | nature |  |  |
| Morning | Day trip to Glenorchy and Paradise (day trip) | A scenic 45-minute lake drive | Glenorchy | nature |  | new |
| Morning | Skyline Gondola and luge |  | Town Centre | cities |  |  |
| Late morning | Bungy jump at Kawarau Bridge |  | Gibbston | nature |  |  |
| Late morning | Shotover jet boat |  | Arthurs Point | nature |  |  |
| Midday | Queenstown Gardens on the peninsula |  | Town Centre | nature |  | new |
| Afternoon | Wine tasting in Gibbston Valley |  | Gibbston | food |  |  |
| Afternoon | Arrowtown's gold-rush streets |  | Arrowtown | history |  |  |
| Afternoon | Queenstown Hill walk |  | Town Centre | nature |  |  |
| Afternoon | ⚑ Lake cruise on the TSS Earnslaw |  | Town Centre | nature |  |  |
| Afternoon | Skiing at Coronet Peak or The Remarkables |  | Coronet Peak | snow | Jun, Jul, Aug, Sep |  |
| Evening | Sunset from the Skyline deck |  | Town Centre | nature |  |  |
| Night | Stargazing beyond the town lights |  | Town Centre | nature |  |  |
| Night | Queenstown's lakefront bars |  | Town Centre | cities |  | new |

| Meal | Pick | Note | Area | Months | Changed |
| --- | --- | --- | --- | --- | --- |
| Breakfast | A flat white and a scone at a café |  | Anywhere |  | new |
| Breakfast | Eggs Benedict with smoked salmon at a café |  | Anywhere |  | new |
| Breakfast | A mince and cheese pie from a bakery | The Kiwi grab-and-go | Anywhere |  | new |
| Breakfast | Pies and coffee at an Arrowtown bakery |  | Arrowtown |  | new |
| Lunch | A gourmet burger in town | The famous spot has a long queue | Town Centre |  | reworded from "Burger lunch in town" |
| Lunch | Fish and chips wrapped in paper |  | Anywhere |  | new |
| Lunch | Green-lipped mussels steamed in white wine |  | Anywhere |  | new |
| Lunch | Seafood chowder at a café |  | Anywhere |  | new |
| Lunch | Cheese platters at a Gibbston Valley winery |  | Gibbston |  | new |
| Lunch | Café plates on Arrowtown's Buckingham Street |  | Arrowtown |  | new |
| Lunch | Bluff oysters, a southern specialty | In season from March | Anywhere | Mar, Apr, May, Jun, Jul, Aug | new |
| Dinner | Lamb or venison at a lakefront restaurant |  | Town Centre |  | reworded from "Dinner on the lakefront" |
| Dinner | Lamb rack with a Central Otago pinot noir |  | Anywhere |  | new |
| Dinner | Blue cod and chips, a southern favorite |  | Anywhere |  | new |
| Dinner | Pub classics by the fire at a local pub |  | Anywhere |  | new |
| Dinner | Bistro dishes in one of Arrowtown's old buildings |  | Arrowtown |  | new |

## Cusco (14 sights, 16 meals)

**Areas:** Historic Centre, San Blas, Sacsayhuamán, Sacred Valley, Machu Picchu, Rainbow Mountain

| Time | Sight | Note | Area | Style | Months | Changed |
| --- | --- | --- | --- | --- | --- | --- |
| Early morning | Plaza de Armas at first light |  | Historic Centre | history |  |  |
| Early morning | Rainbow Mountain trek (day trip) | Leaves around 4 a.m. | Rainbow Mountain | nature |  |  |
| Morning | ⚑ Day trip to Machu Picchu (day trip) | Book trains and tickets ahead | Machu Picchu | history |  |  |
| Morning | Sacred Valley and Pisac market |  | Sacred Valley | history |  |  |
| Late morning | Qorikancha temple |  | Historic Centre | history |  |  |
| Late morning | San Pedro Market |  | Historic Centre | food |  |  |
| Midday | Museo de Arte Precolombino |  | Historic Centre | history |  | new |
| Afternoon | Sacsayhuamán's stone walls |  | Sacsayhuamán | history |  |  |
| Afternoon | San Blas' artisan streets |  | San Blas | cities |  |  |
| Afternoon | Moray and the Maras salt pans |  | Sacred Valley | history |  |  |
| Afternoon | Cusco Cathedral |  | Historic Centre | history |  |  |
| Evening | Pisco sour at sunset over the plaza |  | Historic Centre | food |  |  |
| Evening | Andean folk dances at the Centro Qosqo de Arte Nativo |  | Historic Centre | cities |  | new |
| Night | Stargazing above the Sacred Valley |  | Sacred Valley | nature |  |  |

| Meal | Pick | Note | Area | Months | Changed |
| --- | --- | --- | --- | --- | --- |
| Breakfast | Mate de coca with bread and jam | Cusco's morning tea | Anywhere |  | new |
| Breakfast | Tamales and api from a street vendor | Api is a warm purple corn drink | Anywhere |  | new |
| Breakfast | Quinoa porridge with fruit at a café |  | Anywhere |  | new |
| Breakfast | Fresh juice at San Pedro Market's stalls | Order a jugo surtido, mixed fruit | Historic Centre |  | new |
| Lunch | Lomo saltado at a local restaurant | Stir-fried beef with fries and rice | Anywhere |  | reworded from "Lomo saltado lunch" |
| Lunch | A menú at a neighborhood picantería | Soup, a main and chicha morada | Anywhere |  | new |
| Lunch | Roast cuy at a traditional quinta | Guinea pig, an Andean classic | Anywhere |  | new |
| Lunch | Soup and set plates at San Pedro Market's stalls |  | Historic Centre |  | new |
| Lunch | Trout from the Urubamba at a valley restaurant |  | Sacred Valley |  | new |
| Lunch | Peruvian dishes in Aguas Calientes |  | Machu Picchu |  | new |
| Lunch | Chiriuchu, the Corpus Christi feast dish | Served around the June festival | Anywhere | Jun | new |
| Dinner | Andean dishes with live music in a peña | Folk bands play as you eat | Historic Centre |  | reworded from "Andean dinner with live music" |
| Dinner | Alpaca and quinoa at a Novoandino restaurant |  | Anywhere |  | new |
| Dinner | Rocoto relleno, a stuffed spicy pepper |  | Anywhere |  | new |
| Dinner | Pollo a la brasa at a chicken joint | With fries and ají sauces | Anywhere |  | new |
| Dinner | Bistro dishes in a San Blas courtyard |  | San Blas |  | new |

## San José (14 sights, 17 meals)

**Areas:** Downtown, Barrio Escalante, La Sabana, Escazú, Heredia, Poás, Pacuare River

| Time | Sight | Note | Area | Style | Months | Changed |
| --- | --- | --- | --- | --- | --- | --- |
| Early morning | Birdwatching at dawn |  | Heredia | nature |  |  |
| Morning | ⚑ Day trip to Poás Volcano (day trip) | Book a park entry time ahead | Poás | nature |  |  |
| Morning | White-water rafting on the Pacuare (day trip) | A full day, with a riverside picnic | Pacuare River | nature |  |  |
| Morning | La Paz Waterfall Gardens |  | Poás | nature |  |  |
| Late morning | National Museum and the Plaza de la Democracia |  | Downtown | history |  |  |
| Late morning | Coffee farm tour in the hills |  | Heredia | food |  |  |
| Midday | Avenida Central's pedestrian street |  | Downtown | cities |  | new |
| Afternoon | Gold Museum under the plaza |  | Downtown | history |  |  |
| Afternoon | National Theatre |  | Downtown | history |  |  |
| Afternoon | Jade Museum's pre-Columbian collection |  | Downtown | history |  | new |
| Afternoon | ⚑ Costa Rican Art Museum in La Sabana park |  | La Sabana | cities |  | new |
| Evening | Sunset from the hills of Escazú |  | Escazú | nature |  |  |
| Night | Live music in Barrio Amón |  | Downtown | cities |  |  |
| Night | Craft beer and cocktail bars in Barrio Escalante |  | Barrio Escalante | cities |  | new |

| Meal | Pick | Note | Area | Months | Changed |
| --- | --- | --- | --- | --- | --- |
| Breakfast | Gallo pinto with eggs and natilla | Splash on some Salsa Lizano | Anywhere |  | new |
| Breakfast | Tortilla con queso at a soda |  | Anywhere |  | new |
| Breakfast | Fresh fruit and a batido at a soda | Blended with milk or water | Anywhere |  | new |
| Breakfast | Coffee in the National Theatre's café | Under the 1890s painted ceilings | Downtown |  | new |
| Lunch | A casado at the Central Market's sodas | Rice, beans, salad and a meat | Downtown |  | reworded from "Casado lunch at the Central Market" |
| Lunch | Arroz con pollo at a soda |  | Anywhere |  | new |
| Lunch | Olla de carne, a hearty beef and vegetable soup |  | Anywhere |  | new |
| Lunch | Ceviche with soda crackers |  | Anywhere |  | new |
| Lunch | Typical dishes at a Heredia coffee farm |  | Heredia |  | new |
| Lunch | Fresh trout at a roadside restaurant near Poás |  | Poás |  | new |
| Lunch | A riverside picnic on the Pacuare rafting trip |  | Pacuare River |  | new |
| Dinner | Restaurants on Barrio Escalante's Calle 33 |  | Barrio Escalante |  | reworded from "Dinner in Barrio Escalante" |
| Dinner | Chifrijo and a cold Imperial at a bar | Rice, beans, chicharrón and pico | Anywhere |  | new |
| Dinner | Sopa negra, black bean soup with an egg |  | Anywhere |  | new |
| Dinner | Whole fried fish with patacones |  | Anywhere |  | new |
| Dinner | Costa Rican classics in a Barrio Amón restaurant |  | Downtown |  | new |
| Dinner | Grilled meats with valley views in the Escazú hills |  | Escazú |  | new |

## Nairobi (15 sights, 16 meals)

**Areas:** Langata, Karen, City Centre, Westlands, Ngong Hills, Naivasha, Masai Mara

| Time | Sight | Note | Area | Style | Months | Changed |
| --- | --- | --- | --- | --- | --- | --- |
| Early morning | Nairobi National Park game drive at dawn |  | Langata | nature |  |  |
| Morning | Giraffe Centre |  | Langata | nature |  |  |
| Morning | ⚑ Masai Mara for the Great Migration (day trip) |  | Masai Mara | nature | Jul, Aug, Sep, Oct |  |
| Morning | Day trip to Lake Naivasha and Hell's Gate (day trip) | Cycle past zebras in the gorge | Naivasha | nature |  | new |
| Late morning | Sheldrick Elephant Orphanage | Book the 11 a.m. visit ahead | Langata | nature |  |  |
| Late morning | Karen Blixen Museum |  | Karen | history |  |  |
| Late morning | Nairobi National Museum |  | City Centre | history |  |  |
| Midday | The view from KICC's rooftop helipad |  | City Centre | cities |  | new |
| Afternoon | Kazuri bead workshop |  | Karen | cities |  |  |
| Afternoon | ⚑ Maasai Market |  | City Centre | cities |  |  |
| Afternoon | Ngong Hills walk | Go with a ranger or a guide | Ngong Hills | nature |  |  |
| Afternoon | Karura Forest's waterfall trail |  | Westlands | nature |  | new |
| Afternoon | Traditional dances at the Bomas of Kenya |  | Langata | history |  | new |
| Evening | Sunset from a rooftop in Westlands |  | Westlands | cities |  |  |
| Night | Live music in Westlands |  | Westlands | cities |  |  |

| Meal | Pick | Note | Area | Months | Changed |
| --- | --- | --- | --- | --- | --- |
| Breakfast | Mandazi and chai at a local café | Sweet fried dough with spiced tea | Anywhere |  | new |
| Breakfast | Chapati with beans or eggs |  | Anywhere |  | new |
| Breakfast | Uji, a warm millet porridge |  | Anywhere |  | new |
| Breakfast | Kenyan coffee at a Westlands café | Grown in the nearby highlands | Westlands |  | new |
| Lunch | Nyama choma, grilled goat, at a local joint | With kachumbari and ugali | Anywhere |  | reworded from "Nyama choma lunch" |
| Lunch | Pilau, spiced rice, with beef stew |  | Anywhere |  | new |
| Lunch | Fried tilapia with ugali and greens |  | Anywhere |  | new |
| Lunch | Plates at a garden restaurant in leafy Langata |  | Langata |  | new |
| Lunch | A café in the gardens by the Karen Blixen Museum |  | Karen |  | new |
| Lunch | Grilled fish by Lake Naivasha |  | Naivasha |  | new |
| Lunch | A bush picnic on a Mara game drive |  | Masai Mara |  | new |
| Dinner | Kenyan classics: ugali, sukuma wiki and stew |  | Anywhere |  | reworded from "Dinner at a Kenyan restaurant" |
| Dinner | A meat feast at Carnivore on Langata Road | Grilled on Maasai swords | Langata |  | new |
| Dinner | Swahili coconut fish curry with pilau |  | Anywhere |  | new |
| Dinner | Kienyeji chicken, slow-cooked free-range |  | Anywhere |  | new |
| Dinner | Indian curries in Westlands and Parklands |  | Westlands |  | new |

## Cape Town (15 sights, 17 meals)

**Areas:** City Bowl, V&A Waterfront, Table Mountain, Camps Bay, Kirstenbosch, Simon's Town, Stellenbosch, Cape Point, Hermanus

| Time | Sight | Note | Area | Style | Months | Changed |
| --- | --- | --- | --- | --- | --- | --- |
| Early morning | Lion's Head sunrise hike |  | Table Mountain | nature |  |  |
| Morning | Table Mountain cable car | It closes in high winds | Table Mountain | nature |  |  |
| Morning | Boulders Beach penguins |  | Simon's Town | nature |  |  |
| Morning | Whale watching in Hermanus (day trip) | June to November | Hermanus | nature | Jun, Jul, Aug, Sep, Oct, Nov |  |
| Late morning | Cape Point and the Cape of Good Hope (day trip) | Drive back over Chapman's Peak | Cape Point | nature |  |  |
| Late morning | Robben Island ferry | Book ahead; wind cancels some sailings | V&A Waterfront | history |  |  |
| Late morning | District Six Museum |  | City Bowl | history |  | new |
| Midday | The Company's Garden and its museums |  | City Bowl | nature |  | new |
| Afternoon | Kirstenbosch Gardens |  | Kirstenbosch | nature |  |  |
| Afternoon | Bo-Kaap's colourful streets |  | City Bowl | history |  |  |
| Afternoon | Wine tasting in Stellenbosch |  | Stellenbosch | food |  |  |
| Afternoon | Zeitz MOCAA in the old grain silo |  | V&A Waterfront | cities |  | new |
| Evening | Sunset at Camps Bay |  | Camps Bay | beaches |  |  |
| Evening | Sunset picnic on Signal Hill |  | Table Mountain | nature |  | new |
| Night | Long Street's bars |  | City Bowl | cities |  |  |

| Meal | Pick | Note | Area | Months | Changed |
| --- | --- | --- | --- | --- | --- |
| Breakfast | Rusks dunked in rooibos tea |  | Anywhere |  | new |
| Breakfast | Eggs with boerewors sausage at a café |  | Anywhere |  | new |
| Breakfast | Mielie pap, maize porridge, with butter |  | Anywhere |  | new |
| Breakfast | Cape Malay koesisters in Bo-Kaap | Spiced, coconut-dusted doughnuts | City Bowl |  | new |
| Lunch | Fish and chips at the V&A Waterfront | Watch the seals by the harbour | V&A Waterfront |  | reworded from "Lunch at the V&A Waterfront" |
| Lunch | A Gatsby, Cape Town's giant sandwich | Big enough to share | Anywhere |  | new |
| Lunch | A boerewors roll from a braai stand |  | Anywhere |  | new |
| Lunch | Samoosas and curry at a Cape Malay takeaway |  | Anywhere |  | new |
| Lunch | Bobotie at a Cape Malay restaurant in Bo-Kaap | Spiced mince under an egg custard | City Bowl |  | new |
| Lunch | Fish and chips by Simon's Town harbour |  | Simon's Town |  | new |
| Lunch | Platters at a Stellenbosch wine estate |  | Stellenbosch |  | new |
| Dinner | Seafood with harbour views at the Waterfront |  | V&A Waterfront |  | reworded from "Dinner at the Waterfront" |
| Dinner | Braaied lamb chops and boerewors |  | Anywhere |  | new |
| Dinner | Grilled line fish of the day |  | Anywhere |  | new |
| Dinner | Springbok or ostrich steak at a grill |  | Anywhere |  | new |
| Dinner | Small plates on Bree Street |  | City Bowl |  | new |
| Dinner | Seafood on Camps Bay's restaurant strip | Book a table for sunset | Camps Bay |  | new |

## Banff (15 sights, 17 meals)

**Areas:** Banff Town, Lake Louise, Bow Valley Parkway, Icefields Parkway, Yoho

| Time | Sight | Note | Area | Style | Months | Changed |
| --- | --- | --- | --- | --- | --- | --- |
| Early morning | Lake Louise at sunrise |  | Lake Louise | nature |  |  |
| Morning | Moraine Lake by shuttle | No private cars; book the shuttle | Lake Louise | nature | Jun, Jul, Aug, Sep |  |
| Morning | Banff Gondola up Sulphur Mountain |  | Banff Town | nature |  |  |
| Morning | Tunnel Mountain summit hike | A short climb from town | Banff Town | nature |  | new |
| Morning | Day trip to Yoho's Emerald Lake (day trip) | Just over the BC border | Yoho | nature |  | new |
| Late morning | Johnston Canyon's falls |  | Bow Valley Parkway | nature |  |  |
| Late morning | Icefields Parkway drive (day trip) | Few services on the way; fill up first | Icefields Parkway | nature |  |  |
| Late morning | Skiing at Sunshine Village or Lake Louise |  | Lake Louise | snow | Jan, Feb, Mar, Apr, Dec |  |
| Afternoon | Banff Upper Hot Springs |  | Banff Town | nature |  |  |
| Afternoon | Cave and Basin National Historic Site |  | Banff Town | history |  |  |
| Afternoon | Bow Falls and the Hoodoos trail |  | Banff Town | nature |  |  |
| Afternoon | Whyte Museum of the Canadian Rockies |  | Banff Town | history |  |  |
| Afternoon | Canoe on Lake Louise |  | Lake Louise | nature | Jun, Jul, Aug, Sep |  |
| Evening | Sunset at Vermilion Lakes |  | Banff Town | nature |  |  |
| Night | Stargazing over the Rockies |  | Banff Town | nature |  |  |

| Meal | Pick | Note | Area | Months | Changed |
| --- | --- | --- | --- | --- | --- |
| Breakfast | Pancakes with maple syrup at a diner |  | Anywhere |  | new |
| Breakfast | Eggs Benedict at a mountain café |  | Anywhere |  | new |
| Breakfast | Coffee and a cinnamon bun at a bakery |  | Anywhere |  | new |
| Breakfast | Pastries and coffee in Lake Louise village |  | Lake Louise |  | new |
| Lunch | Bison burgers on Banff Avenue |  | Banff Town |  | reworded from "Lunch on Banff Avenue" |
| Lunch | Poutine, fries with gravy and cheese curds |  | Anywhere |  | new |
| Lunch | Soup and a sandwich at a mountain café |  | Anywhere |  | new |
| Lunch | An Alberta beef dip sandwich at a pub |  | Anywhere |  | new |
| Lunch | Pub fare in Lake Louise village |  | Lake Louise |  | new |
| Lunch | Tea and soup at the Lake Agnes Tea House | A 3.5 km hike up from the lake | Lake Louise | Jun, Jul, Aug, Sep | new |
| Lunch | A bistro in Field, Yoho's village |  | Yoho |  | new |
| Dinner | Alberta beef at a Banff Avenue steakhouse |  | Banff Town |  | reworded from "Dinner in Banff town" |
| Dinner | Fondue at a chalet-style Banff restaurant |  | Banff Town |  | new |
| Dinner | Elk, bison and venison at a game restaurant |  | Anywhere |  | new |
| Dinner | Pizza and a pint at a brewpub |  | Anywhere |  | new |
| Dinner | Stews and pot pies at a mountain lodge |  | Anywhere |  | new |
| Dinner | Lake views from a Château Lake Louise restaurant | Book ahead | Lake Louise |  | new |

## Salt Lake City (15 sights, 16 meals)

**Areas:** Downtown, Capitol Hill, East Bench, Sugar House, Great Salt Lake, Antelope Island, Park City, Cottonwood Canyons

| Time | Sight | Note | Area | Style | Months | Changed |
| --- | --- | --- | --- | --- | --- | --- |
| Early morning | Ensign Peak sunrise hike |  | Capitol Hill | nature |  |  |
| Morning | Temple Square |  | Downtown | history |  |  |
| Morning | Natural History Museum of Utah |  | East Bench | history |  |  |
| Morning | Skiing at Alta or Snowbird (day trip) | About 40 minutes up the canyon | Cottonwood Canyons | snow | Jan, Feb, Mar, Apr, Dec |  |
| Late morning | Antelope Island's bison and salt flats (day trip) |  | Antelope Island | nature |  |  |
| Late morning | Red Butte Garden |  | East Bench | nature |  |  |
| Late morning | Cathedral of the Madeleine |  | Downtown | history |  | new |
| Midday | Brigham Young's Beehive House | Free guided tours | Downtown | history |  | new |
| Afternoon | Utah State Capitol |  | Capitol Hill | history |  |  |
| Afternoon | Great Salt Lake's shore at Saltair |  | Great Salt Lake | nature |  |  |
| Afternoon | Park City's Main Street |  | Park City | cities |  |  |
| Afternoon | Sugar House Park and Highland Drive |  | Sugar House | cities |  | new |
| Afternoon | Hiking in Big Cottonwood Canyon |  | Cottonwood Canyons | nature | Jun, Jul, Aug, Sep |  |
| Evening | Sunset from the Capitol steps |  | Capitol Hill | cities |  |  |
| Night | A Utah Jazz game or a show |  | Downtown | cities |  |  |

| Meal | Pick | Note | Area | Months | Changed |
| --- | --- | --- | --- | --- | --- |
| Breakfast | Utah scones with honey butter | Fried dough, not a British scone | Anywhere |  | new |
| Breakfast | Biscuits and gravy at a neighborhood diner |  | Anywhere |  | new |
| Breakfast | Huevos rancheros at a Mexican café |  | Anywhere |  | new |
| Breakfast | Pastries and coffee at a downtown bakery |  | Downtown |  | new |
| Lunch | A pastrami burger with fry sauce | Utah's pink dipping sauce | Anywhere |  | new |
| Lunch | Kalua pork and rice at a Hawaiian grill | Utah has a big Polynesian community | Anywhere |  | new |
| Lunch | Pho at a Vietnamese noodle house |  | Anywhere |  | new |
| Lunch | An Italian sub at Caputo's by Pioneer Park |  | Downtown |  | new |
| Lunch | Sandwiches and soup at a Sugar House café |  | Sugar House |  | reworded from "Lunch in Sugar House" |
| Lunch | Bison burgers at a Main Street saloon |  | Park City |  | new |
| Lunch | A picnic on Antelope Island's shore | Bring food from town | Antelope Island |  | new |
| Dinner | ⚑ Mole at Red Iguana | Known for its moles; expect a line | Downtown |  | reworded from "Dinner downtown" |
| Dinner | Tacos al pastor at a taqueria |  | Anywhere |  | new |
| Dinner | Pub food and a local ale at a brewpub |  | Anywhere |  | new |
| Dinner | Ramen at a neighborhood noodle bar |  | Anywhere |  | new |
| Dinner | Elk or bison at a Main Street restaurant |  | Park City |  | new |

## Zurich (15 sights, 15 meals)

**Areas:** Old Town, Bahnhofstrasse, Seefeld, Zurich West, Uetliberg, Kilchberg, Lucerne, Flumserberg

| Time | Sight | Note | Area | Style | Months | Changed |
| --- | --- | --- | --- | --- | --- | --- |
| Early morning | Lake Zurich's promenade at sunrise |  | Seefeld | nature |  |  |
| Morning | Old Town and the Grossmünster |  | Old Town | history |  |  |
| Morning | Swiss National Museum |  | Bahnhofstrasse | history |  |  |
| Morning | Day trip to Lucerne (day trip) | Trains take under an hour | Lucerne | history |  |  |
| Morning | Ski day trip to the Flumserberg (day trip) | About an hour by train and gondola | Flumserberg | snow | Jan, Feb, Mar, Dec |  |
| Late morning | Uetliberg hike above the city |  | Uetliberg | nature |  |  |
| Late morning | Kunsthaus Zürich |  | Old Town | cities |  |  |
| Midday | Fraumünster's Chagall windows |  | Old Town | history |  | new |
| Afternoon | Bahnhofstrasse and Paradeplatz |  | Bahnhofstrasse | cities |  |  |
| Afternoon | Lake boat cruise | Boats leave from Bürkliplatz | Bahnhofstrasse | nature |  |  |
| Afternoon | Lindt Home of Chocolate |  | Kilchberg | food |  |  |
| Afternoon | Im Viadukt's railway-arch shops |  | Zurich West | cities |  | new |
| Evening | Sunset at the Lindenhof |  | Old Town | cities |  |  |
| Evening | Christmas markets in the old town |  | Old Town | cities | Nov, Dec |  |
| Night | Bars in Zurich West |  | Zurich West | cities |  |  |

| Meal | Pick | Note | Area | Months | Changed |
| --- | --- | --- | --- | --- | --- |
| Breakfast | Gipfeli and a café crème at a bakery | The Swiss croissant | Anywhere |  | new |
| Breakfast | Birchermüesli at a café | Invented in Zurich around 1900 | Anywhere |  | new |
| Breakfast | Zopf bread with butter and jam | A braided Sunday loaf | Anywhere |  | new |
| Breakfast | Coffee and pastries at Sprüngli on Paradeplatz | Try the Luxemburgerli | Bahnhofstrasse |  | new |
| Lunch | Rösti or fondue in an Old Town tavern |  | Old Town |  | reworded from "Rösti or fondue lunch" |
| Lunch | A veal bratwurst from a sausage stand | With a Bürli roll and mustard | Anywhere |  | new |
| Lunch | Älplermagronen with applesauce | Alpine pasta with potato and cheese | Anywhere |  | new |
| Lunch | Wurstsalat with cheese at a Beiz | Sausage salad; a Beiz is a pub | Anywhere |  | new |
| Lunch | The vegetarian buffet at Hiltl, since 1898 | Pay by weight | Bahnhofstrasse |  | new |
| Lunch | Lucerne's Chügelipastete, a puff-pastry pie | Veal and mushrooms in cream | Lucerne |  | new |
| Dinner | Zürcher Geschnetzeltes and rösti in the Niederdorf | Veal strips in a cream sauce | Old Town |  | reworded from "Dinner in the Niederdorf" |
| Dinner | Cheese fondue at a Swiss restaurant | The crust at the bottom is a treat | Anywhere |  | new |
| Dinner | Raclette with potatoes and pickles |  | Anywhere |  | new |
| Dinner | Lake perch fillets with tartar sauce | Eglifilets on Swiss menus | Anywhere |  | new |
| Dinner | Swiss classics at Kronenhalle, among Chagalls | Book ahead | Old Town |  | new |

## Sapporo (15 sights, 17 meals)

**Areas:** Odori, Susukino, Maruyama, Mount Moiwa, Higashi-ku, Miyanosawa, Nopporo, Teine, Otaru, Furano

| Time | Sight | Note | Area | Style | Months | Changed |
| --- | --- | --- | --- | --- | --- | --- |
| Early morning | Odori Park at sunrise |  | Odori | cities |  |  |
| Morning | Hokkaido Shrine in Maruyama Park |  | Maruyama | history |  |  |
| Morning | Sapporo Clock Tower |  | Odori | history |  | new |
| Morning | Day trip to Otaru's canal and glassworks (day trip) | About 40 minutes by train | Otaru | history |  |  |
| Morning | Lavender fields in Furano (day trip) | About two hours each way | Furano | nature | Jul |  |
| Late morning | Sapporo Beer Museum |  | Higashi-ku | food |  |  |
| Late morning | Historical Village of Hokkaido |  | Nopporo | history |  |  |
| Midday | Tanukikoji's covered shopping street |  | Odori | cities |  | new |
| Afternoon | Moerenuma Park |  | Higashi-ku | nature |  |  |
| Afternoon | Shiroi Koibito Park |  | Miyanosawa | food |  |  |
| Afternoon | Sapporo TV Tower and an Odori Park walk |  | Odori | cities |  |  |
| Afternoon | ⚑ Skiing at Sapporo Teine | About 40 minutes from downtown | Teine | snow | Jan, Feb, Mar, Dec | reworded from "Skiing at Niseko or Teine" |
| Afternoon | Sapporo Snow Festival |  | Odori | cities | Feb |  |
| Evening | Mount Moiwa ropeway at sunset |  | Mount Moiwa | cities |  |  |
| Night | Susukino's nightlife |  | Susukino | cities |  |  |

| Meal | Pick | Note | Area | Months | Changed |
| --- | --- | --- | --- | --- | --- |
| Breakfast | Kaisendon at Nijo Market | A bowl of rice topped with seafood | Odori |  | reworded from "Seafood breakfast at Nijo Market" |
| Breakfast | Melonpan and Hokkaido milk at a bakery |  | Anywhere |  | new |
| Breakfast | A morning set at a kissaten | Toast, an egg and coffee | Anywhere |  | new |
| Breakfast | Onigiri and hot tea from a konbini | Try salmon or ikura | Anywhere |  | new |
| Lunch | Soup curry at a Sapporo curry house | Pick your spice level | Anywhere |  | reworded from "Soup curry lunch" |
| Lunch | Zangi, Hokkaido's fried chicken, with rice |  | Anywhere |  | new |
| Lunch | Conveyor-belt sushi with Hokkaido seafood |  | Anywhere |  | new |
| Lunch | A bento from Odori's department-store food halls |  | Odori |  | new |
| Lunch | Sushi on Otaru's Sushi-ya Dori |  | Otaru |  | new |
| Lunch | ⚑ Omu curry, Furano's omelet curry | Served with a bottle of local milk | Furano |  | new |
| Dinner | Miso ramen in Susukino's Ramen Alley | Order it with butter and corn | Susukino |  | reworded from "Miso ramen in Ramen Alley" |
| Dinner | Jingisukan at the Sapporo Beer Garden | Lamb grilled on a dome-shaped pan | Higashi-ku |  | new |
| Dinner | Hairy crab and king crab at a Susukino crab house |  | Susukino |  | new |
| Dinner | Seafood and sake at a Tanukikoji izakaya |  | Odori |  | new |
| Dinner | Small plates and Sapporo Classic at an izakaya | A beer sold only in Hokkaido | Anywhere |  | new |
| Dinner | Robatayaki: seafood grilled at the counter |  | Anywhere |  | new |
| Dinner | Jingisukan at a smoky lamb grill |  | Anywhere |  | new |

## Lake Tahoe (16 sights, 16 meals)

**Areas:** South Lake Tahoe, Emerald Bay, West Shore, Tahoe City, Olympic Valley, Incline Village

| Time | Sight | Note | Area | Style | Months | Changed |
| --- | --- | --- | --- | --- | --- | --- |
| Early morning | Sunrise at Emerald Bay |  | Emerald Bay | nature |  |  |
| Morning | ⚑ Vikingsholm and the Emerald Bay trail | A steep mile down to the shore | Emerald Bay | history |  |  |
| Morning | Heavenly Gondola |  | South Lake Tahoe | nature |  |  |
| Morning | Skiing at Heavenly (day trip) | Lifts right from the village | South Lake Tahoe | snow | Jan, Feb, Mar, Apr, Dec | reworded from "Skiing at Palisades or Heavenly" |
| Morning | Skiing at Palisades Tahoe (day trip) | The 1960 Winter Olympics' valley | Olympic Valley | snow | Jan, Feb, Mar, Apr, Dec | reworded from "Skiing at Palisades or Heavenly" |
| Late morning | Sand Harbor's clear coves |  | Incline Village | beaches |  |  |
| Late morning | Kayak or paddleboard the lake |  | Incline Village | nature | Jun, Jul, Aug, Sep |  |
| Afternoon | Bike the Tahoe East Shore Trail |  | Incline Village | nature |  |  |
| Afternoon | Tahoe City and the Truckee River |  | Tahoe City | cities |  |  |
| Afternoon | Eagle Falls hike |  | Emerald Bay | nature |  |  |
| Afternoon | ⚑ Thunderbird Lodge tour |  | Incline Village | history | Jun, Jul, Aug, Sep |  |
| Afternoon | A stroll through Heavenly Village |  | South Lake Tahoe | cities |  | new |
| Evening | Sunset on the west shore |  | West Shore | nature |  |  |
| Evening | Après-ski in Heavenly Village |  | South Lake Tahoe | snow | Jan, Feb, Mar, Dec | reworded from "Après-ski in the village" |
| Night | Stargazing on the shore |  | West Shore | nature |  |  |
| Night | Stateline's casinos and shows |  | South Lake Tahoe | cities |  | new |

| Meal | Pick | Note | Area | Months | Changed |
| --- | --- | --- | --- | --- | --- |
| Breakfast | Pancakes at a mountain diner |  | Anywhere |  | new |
| Breakfast | An egg-and-chorizo burrito to go | Fuel for a ski or hike day | Anywhere |  | new |
| Breakfast | Coffee and a scone at a lakeside café |  | Anywhere |  | new |
| Breakfast | Eggs Benedict at a Tahoe City café |  | Tahoe City |  | new |
| Breakfast | Hash browns and eggs at a South Lake Tahoe diner |  | South Lake Tahoe |  | new |
| Lunch | Fish tacos at a South Lake Tahoe beach grill |  | South Lake Tahoe |  | reworded from "Lunch in South Lake Tahoe" |
| Lunch | A deli sandwich packed for the trail |  | Anywhere |  | new |
| Lunch | Burgers and fries at a lakeside grill |  | Anywhere |  | new |
| Lunch | Pizza and a pint at a ski-town pizzeria |  | Anywhere |  | new |
| Lunch | A picnic at Sand Harbor | Parking fills early in summer | Incline Village |  | new |
| Lunch | Chili in a bread bowl at a ski lodge |  | Olympic Valley | Jan, Feb, Mar, Dec | new |
| Dinner | Trout or steak at a lakeside restaurant | Ask for a window table | Anywhere |  | reworded from "Lakeside dinner" |
| Dinner | Burritos and margaritas at a Mexican cantina |  | Anywhere |  | new |
| Dinner | Pub food and a local IPA at a brewpub |  | Anywhere |  | new |
| Dinner | Steak with a view at a Stateline casino |  | South Lake Tahoe |  | new |
| Dinner | Seafood with a lake view in Incline Village |  | Incline Village |  | new |

## Mexico City (16 sights, 17 meals)

**Areas:** Centro Histórico, Chapultepec, Polanco, Roma-Condesa, Reforma, Coyoacán, Xochimilco, Teotihuacan

| Time | Sight | Note | Area | Style | Months | Changed |
| --- | --- | --- | --- | --- | --- | --- |
| Early morning | Chapultepec Park at sunrise |  | Chapultepec | nature |  |  |
| Morning | Day trip to Teotihuacan's pyramids (day trip) | About an hour by bus from Terminal Norte | Teotihuacan | history |  |  |
| Morning | Templo Mayor and the Zócalo |  | Centro Histórico | history |  |  |
| Morning | Chapultepec Castle |  | Chapultepec | history |  | new |
| Late morning | National Museum of Anthropology |  | Chapultepec | history |  |  |
| Late morning | Frida Kahlo Museum in Coyoacán | Book tickets online ahead | Coyoacán | cities |  |  |
| Midday | ⚑ Diego Rivera's murals at the Palacio Nacional | Bring ID to get in | Centro Histórico | history |  | new |
| Afternoon | Palacio de Bellas Artes |  | Centro Histórico | cities |  |  |
| Afternoon | Xochimilco's trajineras |  | Xochimilco | cities |  |  |
| Afternoon | Roma and Condesa's streets |  | Roma-Condesa | cities |  |  |
| Afternoon | Museo Soumaya's silver-tiled building |  | Polanco | cities |  | new |
| Afternoon | Jacarandas in bloom along Reforma |  | Reforma | nature | Mar, Apr |  |
| Afternoon | Day of the Dead altars and parades |  | Centro Histórico | history | Oct, Nov |  |
| Evening | Sunset from the Torre Latinoamericana |  | Centro Histórico | cities |  |  |
| Night | Mariachis at Plaza Garibaldi |  | Centro Histórico | cities |  |  |
| Night | ⚑ Lucha libre at Arena México | Usually Tuesday and Friday nights | Roma-Condesa | cities |  |  |

| Meal | Pick | Note | Area | Months | Changed |
| --- | --- | --- | --- | --- | --- |
| Breakfast | Chilaquiles at a fonda | Green or red salsa, with an egg | Anywhere |  | new |
| Breakfast | Tamales and atole from a street cart | Try a guajolota, a tamal in a roll | Anywhere |  | new |
| Breakfast | Pan dulce and café de olla at a panadería | Pick with a tray and tongs | Anywhere |  | new |
| Breakfast | Churros and hot chocolate at El Moro |  | Centro Histórico |  | new |
| Breakfast | Pastries and coffee at a Roma Norte bakery |  | Roma-Condesa |  | new |
| Lunch | Tacos al pastor at a street stand | Ask for it con todo, with pineapple | Anywhere |  | reworded from "Tacos al pastor lunch" |
| Lunch | A comida corrida at a fonda | Soup, rice, a main and agua fresca | Anywhere |  | new |
| Lunch | Quesadillas from a street comal | Cheese isn't a given here; ask | Anywhere |  | new |
| Lunch | Enchiladas at Café de Tacuba, since 1912 |  | Centro Histórico |  | new |
| Lunch | Tuna tostadas at Contramar in Roma Norte | Book ahead | Roma-Condesa |  | new |
| Lunch | Tostadas at the Mercado de Coyoacán |  | Coyoacán |  | new |
| Lunch | Barbacoa and pulque by the pyramids |  | Teotihuacan |  | new |
| Dinner | A modern Mexican tasting menu in Polanco | Book weeks ahead | Polanco |  | reworded from "Dinner in Polanco" |
| Dinner | Tacos de suadero at a late-night taquería |  | Anywhere |  | new |
| Dinner | Pozole at a pozolería | Add oregano, chile and lime | Anywhere |  | new |
| Dinner | Mole poblano at a traditional restaurant |  | Anywhere |  | new |
| Dinner | Botanas and tequila at an old Centro cantina | Some still serve free botanas | Centro Histórico |  | new |

## Lima (13 sights, 16 meals)

**Areas:** Miraflores, Barranco, Centro de Lima, Pueblo Libre, Pachacamac

| Time | Sight | Note | Area | Style | Months | Changed |
| --- | --- | --- | --- | --- | --- | --- |
| Early morning | Malecón cliff walk in Miraflores |  | Miraflores | nature |  |  |
| Morning | Historic centre and the Plaza Mayor |  | Centro de Lima | history |  |  |
| Morning | Larco Museum |  | Pueblo Libre | history |  |  |
| Morning | Day trip to Pachacamac's temples (day trip) | About an hour south of the city | Pachacamac | history |  | new |
| Late morning | Huaca Pucllana's adobe pyramid |  | Miraflores | history |  |  |
| Late morning | Barranco's murals and bridge |  | Barranco | cities |  |  |
| Afternoon | San Francisco Monastery's catacombs |  | Centro de Lima | history |  |  |
| Afternoon | Paragliding off the Miraflores cliffs | Tandem flights, wind permitting | Miraflores | nature |  |  |
| Afternoon | Parque del Amor |  | Miraflores | cities |  |  |
| Afternoon | MALI, the Lima Art Museum |  | Centro de Lima | cities |  | new |
| Evening | Sunset on the Malecón |  | Miraflores | nature |  |  |
| Night | The Magic Water Circuit's fountains |  | Centro de Lima | cities |  |  |
| Night | Bars and peñas in Barranco | Afro-Peruvian music at a peña | Barranco | cities |  | new |

| Meal | Pick | Note | Area | Months | Changed |
| --- | --- | --- | --- | --- | --- |
| Breakfast | Pan con chicharrón at a sanguchería | With sweet potato and salsa criolla | Anywhere |  | new |
| Breakfast | A Peruvian tamal from a bakery | Corn dough with chicken or pork | Anywhere |  | new |
| Breakfast | Fresh juice at a market juguería | Try papaya or maracuyá | Anywhere |  | new |
| Breakfast | Coffee and alfajores at a Miraflores café |  | Miraflores |  | new |
| Breakfast | Coffee and pastries at a Barranco café |  | Barranco |  | new |
| Lunch | Ceviche at a cevichería | Limeños eat it at midday | Anywhere |  | reworded from "Ceviche lunch at a cevichería" |
| Lunch | A set menú at a neighborhood restaurant | A starter, a main and a drink | Anywhere |  | new |
| Lunch | Lomo saltado at a criollo restaurant |  | Anywhere |  | new |
| Lunch | Tiradito at a Miraflores cevichería |  | Miraflores |  | new |
| Lunch | Chifa in Barrio Chino off Calle Capón | Chinese-Peruvian cooking | Centro de Lima |  | new |
| Lunch | ⚑ Pachamanca at a country restaurant near Pachacamac | Meat and potatoes from an earth oven | Pachacamac |  | new |
| Dinner | Japanese-Peruvian Nikkei plates in Miraflores | Book ahead at the famous ones | Miraflores |  | reworded from "Nikkei dinner" |
| Dinner | Anticuchos from a street grill | Beef heart skewers with potato | Anywhere |  | new |
| Dinner | Pollo a la brasa at a pollería | With fries and ají sauces | Anywhere |  | new |
| Dinner | Arroz chaufa at a neighborhood chifa |  | Anywhere |  | new |
| Dinner | Criollo dishes and pisco sours in Barranco |  | Barranco |  | new |

## Bangkok (14 sights, 17 meals)

**Areas:** Old City, Riverside, Chinatown, Siam, Silom, Chatuchak, Ayutthaya, Damnoen Saduak

| Time | Sight | Note | Area | Style | Months | Changed |
| --- | --- | --- | --- | --- | --- | --- |
| Early morning | Wat Arun at sunrise |  | Riverside | history |  |  |
| Morning | Grand Palace and Wat Phra Kaew | Cover shoulders and knees | Old City | history |  |  |
| Morning | Wat Pho's reclining Buddha |  | Old City | history |  |  |
| Morning | Day trip to Ayutthaya's temples (day trip) | About 90 minutes north | Ayutthaya | history |  |  |
| Morning | Floating market at Damnoen Saduak (day trip) | Leave early; about two hours away | Damnoen Saduak | cities |  |  |
| Late morning | Jim Thompson House |  | Siam | history |  |  |
| Late morning | Wat Traimit's Golden Buddha |  | Chinatown | history |  | new |
| Afternoon | Chao Phraya river boat |  | Riverside | cities |  |  |
| Afternoon | Chatuchak Weekend Market | Weekends | Chatuchak | cities |  |  |
| Afternoon | Lumpini Park |  | Silom | nature |  |  |
| Afternoon | Golden Mount at Wat Saket |  | Old City | history |  | new |
| Evening | Rooftop bar at sunset |  | Silom | cities |  |  |
| Night | ⚑ Muay Thai fight night |  | Old City | cities |  |  |
| Night | Loy Krathong lanterns on the river |  | Riverside | cities | Nov |  |

| Meal | Pick | Note | Area | Months | Changed |
| --- | --- | --- | --- | --- | --- |
| Breakfast | Jok rice porridge from a street stall | With an egg and ginger | Anywhere |  | new |
| Breakfast | Patongo and soy milk from a morning cart | Thai fried dough sticks | Anywhere |  | new |
| Breakfast | Grilled pork and sticky rice from a cart | Moo ping, a street favorite | Anywhere |  | new |
| Breakfast | Toast with pandan custard at On Lok Yun, since 1933 | Add pan-fried eggs and Thai coffee | Old City |  | new |
| Lunch | Pad thai from a street wok |  | Anywhere |  | reworded from "Pad thai lunch" |
| Lunch | Khao man gai at a chicken rice shop | Hainanese chicken rice | Anywhere |  | new |
| Lunch | Pad kra pao at a street stall | Holy basil stir-fry; add a fried egg | Anywhere |  | new |
| Lunch | Curry over rice at an Old City khao gaeng shop |  | Old City |  | new |
| Lunch | Thai dishes at a Siam mall food court |  | Siam |  | new |
| Lunch | Boat noodles at the floating market |  | Damnoen Saduak |  | new |
| Lunch | Grilled river prawns at an Ayutthaya riverside spot |  | Ayutthaya |  | new |
| Dinner | Street food along Yaowarat Road | Stalls open after dark | Chinatown |  | reworded from "Yaowarat's street food in Chinatown" |
| Dinner | Pad thai at Thip Samai, since 1966 | Expect a queue | Old City |  | new |
| Dinner | Som tam and grilled chicken at an Isaan spot | Papaya salad with sticky rice | Anywhere |  | new |
| Dinner | Moo kratha, a Thai grill and hot pot |  | Anywhere |  | new |
| Dinner | Tom yum goong at a family restaurant | The hot and sour prawn soup | Anywhere |  | new |
| Dinner | Curry crab at Somboon Seafood |  | Silom |  | new |

## Kyoto & Osaka (15 sights, 18 meals)

**Areas:** Higashiyama, Central Kyoto, Fushimi, Arashiyama, Northwest Kyoto, Minami, Shinsekai, Osaka Castle, Nara

| Time | Sight | Note | Area | Style | Months | Changed |
| --- | --- | --- | --- | --- | --- | --- |
| Early morning | Fushimi Inari's torii gates at dawn |  | Fushimi | history |  |  |
| Morning | Kiyomizu-dera |  | Higashiyama | history |  |  |
| Morning | Arashiyama's bamboo grove | Go early to beat the crowds | Arashiyama | nature |  |  |
| Morning | Nijo Castle's nightingale floors |  | Central Kyoto | history |  | new |
| Late morning | Kinkaku-ji, the Golden Pavilion |  | Northwest Kyoto | history |  |  |
| Late morning | Nara's deer park and Todai-ji (day trip) | About 45 minutes by train | Nara | history |  |  |
| Midday | Hanami in Maruyama Park |  | Higashiyama | nature | Mar, Apr |  |
| Midday | Kuromon Market's seafood stalls |  | Minami | food |  | new |
| Afternoon | Gion's streets and tea houses |  | Higashiyama | history |  |  |
| Afternoon | Osaka Castle |  | Osaka Castle | history |  |  |
| Afternoon | The Philosopher's Path |  | Higashiyama | nature |  |  |
| Afternoon | Autumn leaves at Tofuku-ji |  | Higashiyama | nature | Nov |  |
| Evening | Dotonbori's lights and street food |  | Minami | food |  |  |
| Evening | Pontocho's lantern-lit alley |  | Central Kyoto | cities |  | new |
| Night | Shinsekai and Tsutenkaku at night |  | Shinsekai | cities |  |  |

| Meal | Pick | Note | Area | Months | Changed |
| --- | --- | --- | --- | --- | --- |
| Breakfast | A morning set at a kissaten | Thick toast, an egg and coffee | Anywhere |  | new |
| Breakfast | Grilled fish, rice and miso at a teishoku shop |  | Anywhere |  | new |
| Breakfast | Onigiri and tea from a konbini |  | Anywhere |  | new |
| Breakfast | Fresh bread at a Central Kyoto bakery | Kyoto is a big bread town | Central Kyoto |  | new |
| Lunch | Tamagoyaki and skewers at Nishiki Market | Eat at the stall, not while walking | Central Kyoto |  | reworded from "Nishiki Market lunch" |
| Lunch | Yudofu, simmered tofu, by Nanzen-ji |  | Higashiyama |  | new |
| Lunch | Soba at a neighborhood noodle shop |  | Anywhere |  | new |
| Lunch | A bento from a department-store food hall |  | Anywhere |  | new |
| Lunch | Kyoto-style ramen at a counter shop |  | Anywhere |  | new |
| Lunch | Inari sushi and kitsune udon by the shrine | The fox is Inari's messenger | Fushimi |  | new |
| Lunch | Kakinoha-zushi, Nara's leaf-wrapped sushi |  | Nara |  | new |
| Dinner | Kaiseki in a Gion restaurant | Book ahead | Higashiyama |  | reworded from "Kaiseki dinner in Kyoto" |
| Dinner | Okonomiyaki at a Minami griddle restaurant |  | Minami |  | new |
| Dinner | Kushikatsu in Shinsekai | No double-dipping in the sauce | Shinsekai |  | new |
| Dinner | Obanzai, Kyoto home cooking, near Pontocho |  | Central Kyoto |  | new |
| Dinner | Yakitori and beer at an izakaya |  | Anywhere |  | new |
| Dinner | Sukiyaki with wagyu beef |  | Anywhere |  | new |
| Dinner | Gyoza and beer at a gyoza house |  | Anywhere |  | new |

## Hong Kong (13 sights, 16 meals)

**Areas:** Central, Sheung Wan, The Peak, Tsim Sha Tsui, West Kowloon, Yau Ma Tei, Southern District, Lantau, Macau

| Time | Sight | Note | Area | Style | Months | Changed |
| --- | --- | --- | --- | --- | --- | --- |
| Early morning | Victoria Peak at sunrise |  | The Peak | cities |  |  |
| Morning | The Big Buddha and Ngong Ping (day trip) | Cable car from Tung Chung | Lantau | history |  |  |
| Morning | Day trip to Macau (day trip) | Bring your passport; about an hour away | Macau | history |  | new |
| Morning | Tai Kwun's restored police compound |  | Central | history |  | new |
| Late morning | Star Ferry across the harbour |  | Tsim Sha Tsui | cities |  |  |
| Late morning | Man Mo Temple |  | Sheung Wan | history |  |  |
| Midday | The Mid-Levels Escalator up through Soho |  | Central | cities |  | new |
| Afternoon | Dragon's Back hike |  | Southern District | nature |  |  |
| Afternoon | Stanley Market and beach |  | Southern District | beaches |  |  |
| Afternoon | M+ museum in West Kowloon |  | West Kowloon | cities |  |  |
| Evening | Symphony of Lights from Tsim Sha Tsui |  | Tsim Sha Tsui | cities |  |  |
| Night | Temple Street Night Market |  | Yau Ma Tei | food |  |  |
| Night | Lan Kwai Fong's bars |  | Central | cities |  |  |

| Meal | Pick | Note | Area | Months | Changed |
| --- | --- | --- | --- | --- | --- |
| Breakfast | Dim sum at a Cantonese teahouse | Order har gow and siu mai | Anywhere |  | reworded from "Dim sum breakfast" |
| Breakfast | Milk tea and a pineapple bun at a cha chaan teng |  | Anywhere |  | new |
| Breakfast | Congee and fried dough at a congee shop |  | Anywhere |  | new |
| Breakfast | Egg tarts at Tai Cheong Bakery |  | Central |  | new |
| Lunch | Roast goose over rice at a siu mei shop |  | Anywhere |  | reworded from "Roast goose lunch" |
| Lunch | Wonton noodles at a noodle shop |  | Anywhere |  | new |
| Lunch | Baked pork chop rice at a cha chaan teng |  | Anywhere |  | new |
| Lunch | Beef brisket noodles at Kau Kee on Gough Street | Expect to share a table | Central |  | new |
| Lunch | Seafood or pub food on Stanley's waterfront |  | Southern District |  | new |
| Lunch | Vegetarian plates at Po Lin Monastery |  | Lantau |  | new |
| Lunch | Pork chop buns and egg tarts in Macau |  | Macau |  | new |
| Dinner | Cantonese seafood and roast meats in Central |  | Central |  | reworded from "Dinner in Central" |
| Dinner | Claypot rice by Temple Street | A winter favorite | Yau Ma Tei |  | new |
| Dinner | Hot pot with beef and fish balls |  | Anywhere |  | new |
| Dinner | Typhoon shelter crab with garlic and chili |  | Anywhere |  | new |
| Dinner | Steamed fish and stir-fries at a Cantonese restaurant |  | Anywhere |  | new |

## New Orleans (14 sights, 17 meals)

**Areas:** French Quarter, Marigny, Tremé, Garden District, Warehouse District, Mid-City, Jean Lafitte

| Time | Sight | Note | Area | Style | Months | Changed |
| --- | --- | --- | --- | --- | --- | --- |
| Early morning | Sunrise on the riverfront Moonwalk |  | French Quarter | cities |  | new |
| Morning | French Quarter walk and Jackson Square |  | French Quarter | history |  |  |
| Morning | National WWII Museum |  | Warehouse District | history |  |  |
| Late morning | Garden District mansions by streetcar |  | Garden District | history |  |  |
| Late morning | Swamp tour | Many tours pick you up in the city | Jean Lafitte | nature |  |  |
| Afternoon | St. Louis Cemetery No. 1 tour | Only with a licensed guide | Tremé | history |  |  |
| Afternoon | Steamboat cruise on the Mississippi |  | French Quarter | cities |  |  |
| Afternoon | Mardi Gras World |  | Warehouse District | cities |  |  |
| Afternoon | City Park and the New Orleans Museum of Art |  | Mid-City | nature |  | new |
| Afternoon | Mardi Gras parades |  | Garden District | cities | Feb, Mar |  |
| Afternoon | Jazz Fest at the Fair Grounds |  | Mid-City | cities | Apr, May |  |
| Evening | Preservation Hall jazz | Book ahead; shows sell out | French Quarter | cities |  |  |
| Night | Live music on Frenchmen Street |  | Marigny | cities |  |  |
| Night | A ghost tour of the French Quarter |  | French Quarter | cities |  | new |

| Meal | Pick | Note | Area | Months | Changed |
| --- | --- | --- | --- | --- | --- |
| Breakfast | Beignets and café au lait at Café du Monde | They come three to an order | French Quarter |  | reworded from "Café du Monde's beignets at dawn" |
| Breakfast | Biscuits and grits at a neighborhood café |  | Anywhere |  | new |
| Breakfast | Grillades and grits, a Creole classic |  | Anywhere |  | new |
| Breakfast | Pain perdu, Creole French toast |  | Anywhere |  | new |
| Breakfast | Coffee and pastries on Magazine Street |  | Garden District |  | new |
| Lunch | A po'boy or a bowl of gumbo | Dressed: lettuce, tomato and mayo | Anywhere |  | reworded from "Po'boy or gumbo lunch" |
| Lunch | Red beans and rice | A Monday tradition | Anywhere |  | new |
| Lunch | Jambalaya at a Creole café |  | Anywhere |  | new |
| Lunch | Boiled crawfish by the pound |  | Anywhere | Feb, Mar, Apr, May | new |
| Lunch | A muffuletta from a French Quarter deli |  | French Quarter |  | new |
| Lunch | Fried chicken at Willie Mae's in Tremé |  | Tremé |  | new |
| Lunch | Turtle soup at Commander's Palace | Dress up a little | Garden District |  | new |
| Dinner | Creole classics at an old French Quarter restaurant | Antoine's dates from 1840 | French Quarter |  | reworded from "Creole dinner in the Quarter" |
| Dinner | Chargrilled oysters at an oyster bar |  | Anywhere |  | new |
| Dinner | Barbecue shrimp, New Orleans style | Not barbecue: butter and black pepper | Anywhere |  | new |
| Dinner | Crawfish étouffée at a Cajun café |  | Anywhere |  | new |
| Dinner | Cajun plates in the Warehouse District |  | Warehouse District |  | new |

## Rome (14 sights, 15 meals)

**Areas:** Centro Storico, Ancient Rome, Vatican, Trastevere, Piazza di Spagna, Villa Borghese, Tivoli

| Time | Sight | Note | Area | Style | Months | Changed |
| --- | --- | --- | --- | --- | --- | --- |
| Early morning | Trevi Fountain before the crowds |  | Centro Storico | history |  |  |
| Morning | Colosseum and the Roman Forum | Book a timed entry ahead | Ancient Rome | history |  |  |
| Morning | Vatican Museums and the Sistine Chapel | Book ahead | Vatican | history |  |  |
| Morning | Day trip to Tivoli's Villa d'Este and Hadrian's Villa (day trip) | About an hour by train or bus | Tivoli | history |  | new |
| Late morning | St. Peter's Basilica | Cover shoulders and knees | Vatican | history |  |  |
| Late morning | The Pantheon |  | Centro Storico | history |  |  |
| Midday | Capitoline Museums |  | Ancient Rome | history |  | new |
| Afternoon | Borghese Gallery and gardens | Entry is timed; book ahead | Villa Borghese | cities |  |  |
| Afternoon | Spanish Steps and Via Condotti |  | Piazza di Spagna | cities |  |  |
| Afternoon | Palatine Hill |  | Ancient Rome | history |  |  |
| Afternoon | Trastevere's lanes and Santa Maria in Trastevere |  | Trastevere | cities |  | new |
| Evening | Sunset from the Gianicolo |  | Trastevere | cities |  |  |
| Evening | Aperitivo in Campo de' Fiori |  | Centro Storico | food |  |  |
| Night | Gelato in a lit-up Piazza Navona |  | Centro Storico | cities |  |  |

| Meal | Pick | Note | Area | Months | Changed |
| --- | --- | --- | --- | --- | --- |
| Breakfast | Cornetto and cappuccino at a bar | Stand at the counter like a Roman | Anywhere |  | new |
| Breakfast | Maritozzo with whipped cream at a pasticceria | Rome's cream-filled bun | Anywhere |  | new |
| Breakfast | Pizza bianca from a forno | Warm, plain and salty | Anywhere |  | new |
| Breakfast | Coffee at Sant'Eustachio by the Pantheon | Try the gran caffè | Centro Storico |  | new |
| Lunch | Carbonara at a Trastevere trattoria |  | Trastevere |  | reworded from "Carbonara lunch in Trastevere" |
| Lunch | Pizza al taglio, sold by weight |  | Anywhere |  | new |
| Lunch | Supplì, Rome's fried rice balls |  | Anywhere |  | new |
| Lunch | Cacio e pepe at a trattoria |  | Anywhere |  | new |
| Lunch | Fried artichokes in the Jewish Ghetto | Best in spring | Centro Storico |  | new |
| Lunch | Pasta at a Tivoli trattoria |  | Tivoli |  | new |
| Dinner | Amatriciana at a Roman trattoria |  | Anywhere |  | new |
| Dinner | Saltimbocca alla romana |  | Anywhere |  | new |
| Dinner | Coda alla vaccinara, Roman oxtail stew |  | Anywhere |  | new |
| Dinner | Abbacchio, roast lamb, at a Centro trattoria |  | Centro Storico |  | new |
| Dinner | Thin Roman pizza at a Trastevere pizzeria |  | Trastevere |  | new |

## Athens (14 sights, 17 meals)

**Areas:** Acropolis, Plaka, Monastiraki, Psyrri, Syntagma, Kolonaki, Exarchia, Athens Riviera, Sounion

| Time | Sight | Note | Area | Style | Months | Changed |
| --- | --- | --- | --- | --- | --- | --- |
| Early morning | The Acropolis at opening | Beat the heat and the crowds | Acropolis | history |  |  |
| Morning | Acropolis Museum |  | Acropolis | history |  |  |
| Morning | Ancient Agora and the Temple of Hephaestus |  | Monastiraki | history |  |  |
| Late morning | Plaka's old streets |  | Plaka | history |  |  |
| Late morning | National Archaeological Museum |  | Exarchia | history |  |  |
| Midday | Roman Agora and the Tower of the Winds |  | Plaka | history |  | new |
| Afternoon | ⚑ Panathenaic Stadium |  | Syntagma | history |  |  |
| Afternoon | National Garden and the guard change at Syntagma |  | Syntagma | cities |  |  |
| Afternoon | Anafiotika's island-style lanes |  | Plaka | cities |  |  |
| Afternoon | Psyrri's street art and workshops |  | Psyrri | cities |  | new |
| Afternoon | Beach afternoon on the Athens Riviera |  | Athens Riviera | beaches | Jun, Jul, Aug, Sep |  |
| Evening | Cape Sounion's Temple of Poseidon at sunset | About 90 minutes by car or bus | Sounion | history |  |  |
| Evening | Sunset from Lycabettus Hill |  | Kolonaki | cities |  |  |
| Night | Rooftop bar facing the Acropolis |  | Monastiraki | cities |  |  |

| Meal | Pick | Note | Area | Months | Changed |
| --- | --- | --- | --- | --- | --- |
| Breakfast | Koulouri, a sesame bread ring, from a cart |  | Anywhere |  | new |
| Breakfast | Bougatsa, a filo pie | Sweet with custard, or savory | Anywhere |  | new |
| Breakfast | Greek yogurt with thyme honey at a café |  | Anywhere |  | new |
| Breakfast | Spanakopita and a freddo espresso at a bakery |  | Anywhere |  | new |
| Lunch | Souvlaki in Monastiraki | Pork in pita with tzatziki | Monastiraki |  | reworded from "Souvlaki lunch in Monastiraki" |
| Lunch | Moussaka at a mageirio, a Greek cookhouse |  | Anywhere |  | new |
| Lunch | Gyros pita from a souvlaki shop |  | Anywhere |  | new |
| Lunch | Gemista, stuffed tomatoes and peppers |  | Anywhere |  | new |
| Lunch | Mezedes on a Plaka taverna terrace |  | Plaka |  | new |
| Lunch | Grilled fish at a seaside taverna |  | Athens Riviera |  | new |
| Dinner | Mezedes at a taverna in Psyrri | Share plates and a carafe of wine | Psyrri |  | reworded from "Taverna dinner in Psyrri" |
| Dinner | Lamb kleftiko at a Plaka taverna |  | Plaka |  | new |
| Dinner | Grilled octopus and ouzo at an ouzeri |  | Anywhere |  | new |
| Dinner | Paidakia, lamb chops, at a psistaria |  | Anywhere |  | new |
| Dinner | Pastitsio at a neighborhood taverna |  | Anywhere |  | new |
| Dinner | Modern Greek plates in Kolonaki |  | Kolonaki |  | new |
| Dinner | Fresh fish at a taverna below the temple |  | Sounion |  | new |

## Cairo (14 sights, 15 meals)

**Areas:** Giza, Downtown, Islamic Cairo, Coptic Cairo, Zamalek, Saqqara

| Time | Sight | Note | Area | Style | Months | Changed |
| --- | --- | --- | --- | --- | --- | --- |
| Early morning | Pyramids of Giza at opening |  | Giza | history |  |  |
| Morning | The Grand Egyptian Museum |  | Giza | history |  |  |
| Morning | Saqqara and the Step Pyramid (day trip) | Pair it with Memphis and Dahshur | Saqqara | history |  |  |
| Late morning | The Egyptian Museum in Tahrir Square |  | Downtown | history |  |  |
| Late morning | Islamic Cairo and Al-Azhar Mosque | Dress modestly for the mosques | Islamic Cairo | history |  |  |
| Afternoon | Khan el-Khalili bazaar |  | Islamic Cairo | cities |  |  |
| Afternoon | Citadel of Saladin |  | Islamic Cairo | history |  |  |
| Afternoon | Coptic Cairo's churches |  | Coptic Cairo | history |  |  |
| Afternoon | Al-Azhar Park's gardens over the old city |  | Islamic Cairo | nature |  | new |
| Evening | Felucca sail on the Nile at sunset |  | Downtown | cities |  |  |
| Evening | Sound and light show at the pyramids |  | Giza | history |  |  |
| Night | ⚑ Tanoura dancers at the Wikala of al-Ghuri | A few nights a week | Islamic Cairo | cities |  | new |
| Night | Mint tea at El Fishawy, Khan el-Khalili's old café |  | Islamic Cairo | cities |  | new |
| Night | Cairo Tower at night |  | Zamalek | cities |  | new |

| Meal | Pick | Note | Area | Months | Changed |
| --- | --- | --- | --- | --- | --- |
| Breakfast | Ful medames and taameya from a street cart | Fava beans and Egyptian falafel | Anywhere |  | new |
| Breakfast | Feteer meshaltet, a flaky layered pie | With honey or cheese | Anywhere |  | new |
| Breakfast | Basterma and eggs with baladi bread |  | Anywhere |  | new |
| Breakfast | Ful and falafel at Felfela, since 1959 |  | Downtown |  | new |
| Lunch | Koshari from a koshari shop | Rice, lentils, pasta and fried onions | Anywhere |  | reworded from "Koshari lunch" |
| Lunch | Hawawshi, spiced meat baked in bread |  | Anywhere |  | new |
| Lunch | Molokhia with chicken and rice |  | Anywhere |  | new |
| Lunch | Koshari at Abou Tarek |  | Downtown |  | new |
| Lunch | Stuffed pigeon near Al-Azhar | Hamam mahshi, an Egyptian classic | Islamic Cairo |  | new |
| Lunch | Grilled plates with a view of the pyramids |  | Giza |  | new |
| Dinner | A Nile cruise with a buffet and a tanoura show |  | Anywhere |  | reworded from "Dinner cruise on the Nile" |
| Dinner | Fatta with lamb, rice and garlic vinegar |  | Anywhere |  | new |
| Dinner | Mahshi, stuffed vine leaves and peppers |  | Anywhere |  | new |
| Dinner | Mixed grill near Al-Hussein Mosque |  | Islamic Cairo |  | new |
| Dinner | Mezze and grills in Zamalek |  | Zamalek |  | new |

## Prague (14 sights, 16 meals)

**Areas:** Old Town, Josefov, Malá Strana, Hradčany, New Town, Vyšehrad, Letná, Kutná Hora

| Time | Sight | Note | Area | Style | Months | Changed |
| --- | --- | --- | --- | --- | --- | --- |
| Early morning | Charles Bridge at dawn |  | Old Town | history |  |  |
| Morning | Prague Castle and St. Vitus Cathedral |  | Hradčany | history |  |  |
| Morning | Old Town Square and the Astronomical Clock |  | Old Town | history |  |  |
| Morning | Day trip to Kutná Hora's bone chapel (day trip) | About an hour by train | Kutná Hora | history |  | new |
| Late morning | The Jewish Quarter's synagogues | Closed on Saturdays | Josefov | history |  |  |
| Late morning | Petřín Hill and its lookout tower |  | Malá Strana | nature |  |  |
| Midday | Strahov Monastery's library |  | Hradčany | history |  | new |
| Afternoon | Vyšehrad fortress |  | Vyšehrad | history |  |  |
| Afternoon | Wenceslas Square |  | New Town | history |  |  |
| Afternoon | Malá Strana's lanes and the Lennon Wall |  | Malá Strana | cities |  | new |
| Afternoon | ⚑ Letná Park's beer garden |  | Letná | food | Apr, May, Jun, Jul, Aug, Sep, Oct |  |
| Afternoon | Christmas markets in the Old Town |  | Old Town | cities | Nov, Dec |  |
| Evening | Vltava river cruise at sunset |  | Old Town | cities |  |  |
| Night | Classical concert in a church |  | Malá Strana | cities |  |  |

| Meal | Pick | Note | Area | Months | Changed |
| --- | --- | --- | --- | --- | --- |
| Breakfast | Koláče and coffee at a bakery | Round pastries with poppy seed or curd | Anywhere |  | new |
| Breakfast | Chlebíčky, open sandwiches, from a deli |  | Anywhere |  | new |
| Breakfast | Hemenex, Czech ham and eggs, at a café |  | Anywhere |  | new |
| Breakfast | Eggs and coffee at Café Louvre, since 1902 |  | New Town |  | new |
| Lunch | Svíčková at a Czech pub | Beef in cream sauce with dumplings | Anywhere |  | reworded from "Svíčková lunch in a pub" |
| Lunch | Goulash with bread dumplings |  | Anywhere |  | new |
| Lunch | Smažený sýr, fried cheese with tartar sauce |  | Anywhere |  | new |
| Lunch | The polední menu at an Old Town pub | A set soup and main at midday | Old Town |  | new |
| Lunch | Beer and goulash at Strahov's monastery brewery |  | Hradčany |  | new |
| Lunch | Czech plates in Kutná Hora's old town |  | Kutná Hora |  | new |
| Dinner | Roast pork and dumplings at a beer hall | Vepřo knedlo zelo, with sauerkraut | Anywhere |  | reworded from "Czech beer hall dinner" |
| Dinner | Pečené koleno, roast pork knuckle |  | Anywhere |  | new |
| Dinner | Roast duck with red cabbage and dumplings |  | Anywhere |  | new |
| Dinner | Czech food and dark lager at U Fleků | Brewing since 1499 | New Town |  | new |
| Dinner | Tank Pilsner and pub food in the Old Town |  | Old Town |  | new |
| Dinner | Czech cooking in a Malá Strana cellar |  | Malá Strana |  | new |

## Vienna (14 sights, 17 meals)

**Areas:** Innere Stadt, Schönbrunn, Landstraße, Naschmarkt, Leopoldstadt, Grinzing, Wachau

| Time | Sight | Note | Area | Style | Months | Changed |
| --- | --- | --- | --- | --- | --- | --- |
| Early morning | Schönbrunn's gardens at opening |  | Schönbrunn | history |  |  |
| Morning | Schönbrunn Palace | Tickets are timed; book ahead | Schönbrunn | history |  |  |
| Morning | St. Stephen's Cathedral |  | Innere Stadt | history |  |  |
| Morning | Day trip to the Wachau and Melk Abbey (day trip) | About an hour by train to Melk | Wachau | history |  | new |
| Late morning | The Hofburg and the Sisi Museum |  | Innere Stadt | history |  |  |
| Late morning | Kunsthistorisches Museum |  | Innere Stadt | cities |  |  |
| Afternoon | Coffee and cake at a classic café | Try Sachertorte or apple strudel | Innere Stadt | food |  |  |
| Afternoon | The Belvedere and Klimt's The Kiss |  | Landstraße | cities |  |  |
| Afternoon | Naschmarkt | Closed on Sundays | Naschmarkt | food |  |  |
| Afternoon | The Prater and its giant Ferris wheel |  | Leopoldstadt | cities |  |  |
| Afternoon | Vineyard walk from Grinzing up the Kahlenberg |  | Grinzing | nature |  | new |
| Evening | Opera, or a concert at the Musikverein | Opera standing places sell on the day | Innere Stadt | cities |  |  |
| Night | Christmas markets at the Rathaus |  | Innere Stadt | cities | Nov, Dec |  |
| Night | Bars along the Danube Canal |  | Leopoldstadt | cities |  |  |

| Meal | Pick | Note | Area | Months | Changed |
| --- | --- | --- | --- | --- | --- |
| Breakfast | A Melange and a buttered Kaisersemmel | The Viennese café classic | Anywhere |  | new |
| Breakfast | Soft eggs in a glass at a coffee house |  | Anywhere |  | new |
| Breakfast | Topfengolatsche, a quark pastry, at a bakery |  | Anywhere |  | new |
| Breakfast | Coffee and pastries at Demel, since 1786 |  | Innere Stadt |  | new |
| Breakfast | Eggs and coffee at a Naschmarkt café |  | Naschmarkt |  | new |
| Lunch | A plate-sized schnitzel at Figlmüller | Since 1905 | Innere Stadt |  | reworded from "Wiener schnitzel lunch" |
| Lunch | Tafelspitz, boiled beef with apple horseradish |  | Anywhere |  | new |
| Lunch | Würstel from a Würstelstand | Try a Käsekrainer | Anywhere |  | new |
| Lunch | Goulash and a beer at a Beisl | A Beisl is a Viennese pub | Anywhere |  | new |
| Lunch | Falafel or fish at a Naschmarkt stall |  | Naschmarkt |  | new |
| Lunch | Grüner Veltliner and local plates in Dürnstein |  | Wachau |  | new |
| Dinner | Wine and a buffet at a Grinzing Heuriger | A pine branch means it's open | Grinzing |  | reworded from "Heuriger wine tavern dinner" |
| Dinner | Wiener schnitzel with potato salad | The real one is veal | Anywhere |  | new |
| Dinner | Zwiebelrostbraten, beef with crispy onions |  | Anywhere |  | new |
| Dinner | Schweinsbraten, roast pork with dumplings |  | Anywhere |  | new |
| Dinner | Viennese classics at an Innere Stadt Beisl |  | Innere Stadt |  | new |
| Dinner | ⚑ Pork knuckle and Budvar at the Prater's Schweizerhaus |  | Leopoldstadt | Mar, Apr, May, Jun, Jul, Aug, Sep, Oct | new |

## Marrakech (14 sights, 17 meals)

**Areas:** Medina, Kasbah, Guéliz, Agafay, Atlas Mountains

| Time | Sight | Note | Area | Style | Months | Changed |
| --- | --- | --- | --- | --- | --- | --- |
| Early morning | Jardin Majorelle at opening | Book a timed ticket online | Guéliz | nature |  |  |
| Morning | The medina's souks |  | Medina | cities |  |  |
| Morning | ⚑ Bahia Palace |  | Kasbah | history |  |  |
| Morning | Day trip to the Atlas Mountains (day trip) | Imlil or Ourika, about 90 minutes away | Atlas Mountains | nature |  |  |
| Late morning | Ben Youssef Madrasa |  | Medina | history |  |  |
| Late morning | Saadian Tombs |  | Kasbah | history |  |  |
| Midday | Musée Yves Saint Laurent |  | Guéliz | cities |  | new |
| Afternoon | Hammam afternoon |  | Medina | cities |  |  |
| Afternoon | Koutoubia Mosque's gardens |  | Medina | history |  |  |
| Afternoon | Le Jardin Secret |  | Medina | nature |  |  |
| Afternoon | El Badi Palace's ruins and storks |  | Kasbah | history |  | new |
| Evening | Jemaa el-Fna at dusk |  | Medina | cities |  |  |
| Evening | Sunset camel ride in the Agafay desert |  | Agafay | nature |  | new |
| Evening | Mint tea on a rooftop over Jemaa el-Fna |  | Medina | cities |  | new |

| Meal | Pick | Note | Area | Months | Changed |
| --- | --- | --- | --- | --- | --- |
| Breakfast | Msemen pancakes with honey and mint tea | Square, flaky and buttery | Anywhere |  | new |
| Breakfast | Baghrir, the thousand-hole pancake |  | Anywhere |  | new |
| Breakfast | Fresh orange juice and a croissant at a café |  | Anywhere |  | new |
| Breakfast | Bessara, fava bean soup, from a medina stall |  | Medina |  | new |
| Breakfast | Coffee and pastries at a Guéliz café |  | Guéliz |  | new |
| Lunch | A tagine with lemon and olives |  | Anywhere |  | reworded from "Tagine lunch" |
| Lunch | Couscous | Traditionally a Friday dish | Anywhere |  | new |
| Lunch | Grilled brochettes and salads at a grill |  | Anywhere |  | new |
| Lunch | Tanjia and mechoui in Mechoui Alley | Slow-cooked beef and roast lamb | Medina |  | new |
| Lunch | Tagine on a terrace by the Saadian Tombs |  | Kasbah |  | new |
| Lunch | Tagine at a Berber guesthouse in Imlil |  | Atlas Mountains |  | new |
| Dinner | Tagine or couscous on a medina rooftop | Go up for the sunset call to prayer | Medina |  | reworded from "Rooftop dinner over the medina" |
| Dinner | Under the stars at an Agafay desert camp | Camps arrange the transfer | Agafay |  | reworded from "Dinner under the stars in the Agafay desert" |
| Dinner | Food stalls on Jemaa el-Fna |  | Medina |  | new |
| Dinner | Pastilla, a sweet and savory pie |  | Anywhere |  | new |
| Dinner | Harira soup with dates and chebakia |  | Anywhere |  | new |
| Dinner | Kefta tagine with eggs |  | Anywhere |  | new |

## New York (15 sights, 17 meals)

**Areas:** Midtown, Lower Manhattan, Lower East Side, Greenwich Village, Chelsea, Central Park, Upper East Side, DUMBO

| Time | Sight | Note | Area | Style | Months | Changed |
| --- | --- | --- | --- | --- | --- | --- |
| Early morning | Brooklyn Bridge at sunrise |  | DUMBO | cities |  |  |
| Morning | Statue of Liberty and Ellis Island | Book the ferry ahead | Lower Manhattan | history |  |  |
| Morning | Central Park walk |  | Central Park | nature |  |  |
| Late morning | The Met |  | Upper East Side | cities |  |  |
| Late morning | 9/11 Memorial and Museum |  | Lower Manhattan | history |  |  |
| Late morning | Tenement Museum on the Lower East Side | Guided tours only; book ahead | Lower East Side | history |  | new |
| Afternoon | The High Line and Chelsea Market |  | Chelsea | cities |  |  |
| Afternoon | MoMA |  | Midtown | cities |  |  |
| Afternoon | Top of the Rock or the Empire State Building |  | Midtown | cities |  |  |
| Afternoon | Washington Square Park and the Village |  | Greenwich Village | cities |  | new |
| Evening | Sunset from DUMBO |  | DUMBO | cities |  |  |
| Evening | A Broadway show | TKTS sells same-day seats | Midtown | cities |  |  |
| Evening | Rockefeller Center's tree and rink |  | Midtown | cities | Dec |  |
| Night | Times Square at night |  | Midtown | cities |  |  |
| Night | Jazz in Greenwich Village |  | Greenwich Village | cities |  |  |

| Meal | Pick | Note | Area | Months | Changed |
| --- | --- | --- | --- | --- | --- |
| Breakfast | A bagel with lox and cream cheese | Ask for a schmear | Anywhere |  | new |
| Breakfast | A bacon, egg and cheese from a bodega | On a roll, a New York staple | Anywhere |  | new |
| Breakfast | Pancakes at a classic diner |  | Anywhere |  | new |
| Breakfast | Coffee and a pastry in DUMBO |  | DUMBO |  | new |
| Lunch | A New York slice or a bagel sandwich | Fold the slice | Anywhere |  | reworded from "Bagel or pizza lunch" |
| Lunch | Chicken over rice from a halal cart | With white sauce and hot sauce | Anywhere |  | new |
| Lunch | A hot dog from a street cart |  | Anywhere |  | new |
| Lunch | Pastrami on rye at Katz's Delicatessen | Since 1888; keep your ticket | Lower East Side |  | new |
| Lunch | Soup dumplings in Chinatown |  | Lower Manhattan |  | new |
| Lunch | Tacos or a lobster roll at Chelsea Market |  | Chelsea |  | new |
| Lunch | Oysters at the Grand Central Oyster Bar, since 1913 |  | Midtown |  | new |
| Dinner | A mutton chop at Keens Steakhouse, since 1885 | Book ahead | Midtown |  | new |
| Dinner | Pizza at John's of Bleecker Street, since 1929 |  | Greenwich Village |  | new |
| Dinner | The River Café's skyline view under the bridge | Book ahead; dress up | DUMBO |  | new |
| Dinner | Ramen at a noodle bar |  | Anywhere |  | new |
| Dinner | Red-sauce Italian at a neighborhood joint |  | Anywhere |  | new |
| Dinner | A burger and a beer at an old tavern |  | Anywhere |  | new |

## San Francisco (14 sights, 18 meals)

**Areas:** Embarcadero, Fisherman's Wharf, North Beach, Mission, Golden Gate Park, Lands End, Twin Peaks, Alamo Square, Marin, Wine Country

| Time | Sight | Note | Area | Style | Months | Changed |
| --- | --- | --- | --- | --- | --- | --- |
| Early morning | Golden Gate Bridge at sunrise from Battery Spencer |  | Marin | cities |  |  |
| Morning | The Ferry Building's market |  | Embarcadero | food |  |  |
| Morning | Alcatraz | Book ahead | Fisherman's Wharf | history |  |  |
| Morning | Muir Woods' redwoods | Reserve parking or the shuttle | Marin | nature |  |  |
| Morning | Day trip to Napa or Sonoma's wineries (day trip) | About an hour's drive north | Wine Country | food |  | new |
| Late morning | Cable car to Fisherman's Wharf |  | Fisherman's Wharf | cities |  |  |
| Late morning | Golden Gate Park and its gardens |  | Golden Gate Park | nature |  |  |
| Afternoon | Bike across the Golden Gate to Sausalito | Take the ferry back | Marin | cities |  |  |
| Afternoon | Chinatown and North Beach |  | North Beach | cities |  |  |
| Afternoon | Lands End trail |  | Lands End | nature |  |  |
| Afternoon | Exploratorium on the Embarcadero |  | Embarcadero | cities |  |  |
| Afternoon | Mission murals and Dolores Park |  | Mission | cities |  | new |
| Evening | Sunset from Twin Peaks |  | Twin Peaks | cities |  |  |
| Night | Night view from Alamo Square |  | Alamo Square | cities |  |  |

| Meal | Pick | Note | Area | Months | Changed |
| --- | --- | --- | --- | --- | --- |
| Breakfast | A morning bun and coffee at a bakery |  | Anywhere |  | new |
| Breakfast | Dim sum at a Cantonese teahouse |  | Anywhere |  | new |
| Breakfast | Eggs and hash browns at a neighborhood diner |  | Anywhere |  | new |
| Breakfast | Sourdough at Boudin Bakery, since 1849 |  | Fisherman's Wharf |  | new |
| Breakfast | Coffee and pastries at the Ferry Building |  | Embarcadero |  | new |
| Lunch | A Mission-style burrito at a taquería | Order it super | Anywhere |  | reworded from "Mission burrito lunch" |
| Lunch | A deli sandwich on Dutch crunch bread | A crackly Bay Area roll | Anywhere |  | new |
| Lunch | A burger with garlic fries |  | Anywhere |  | new |
| Lunch | Oysters at the Ferry Building |  | Embarcadero |  | new |
| Lunch | Clam chowder in a sourdough bowl at the Wharf |  | Fisherman's Wharf |  | new |
| Lunch | Fish and chips on Sausalito's waterfront |  | Marin |  | new |
| Lunch | A picnic from a wine-country deli | Many wineries have picnic tables | Wine Country |  | new |
| Dinner | Cioppino, the fishermen's stew, in North Beach |  | North Beach |  | reworded from "Dinner in North Beach" |
| Dinner | Ramen at a noodle bar |  | Anywhere |  | new |
| Dinner | Sushi at a neighborhood sushi bar |  | Anywhere |  | new |
| Dinner | Seasonal plates at a California bistro |  | Anywhere |  | new |
| Dinner | Tacos and margaritas on Valencia Street |  | Mission |  | new |
| Dinner | Seafood with a bay view in Sausalito |  | Marin |  | new |

## Toronto (13 sights, 18 meals)

**Areas:** Downtown, Old Town, Distillery District, Kensington-Chinatown, Yorkville, Casa Loma, Toronto Islands, Niagara Falls

| Time | Sight | Note | Area | Style | Months | Changed |
| --- | --- | --- | --- | --- | --- | --- |
| Early morning | Sunrise ferry to the Toronto Islands |  | Toronto Islands | nature |  |  |
| Morning | Royal Ontario Museum |  | Yorkville | history |  |  |
| Morning | Day trip to Niagara Falls (day trip) | About 90 minutes by car or train | Niagara Falls | nature |  |  |
| Late morning | Art Gallery of Ontario |  | Kensington-Chinatown | cities |  |  |
| Late morning | Kensington Market |  | Kensington-Chinatown | cities |  |  |
| Midday | St. Lawrence Market's food hall |  | Old Town | food |  | new |
| Afternoon | CN Tower's EdgeWalk or deck |  | Downtown | cities |  |  |
| Afternoon | Distillery District |  | Distillery District | history |  |  |
| Afternoon | Harbourfront walk |  | Downtown | cities |  |  |
| Afternoon | Casa Loma |  | Casa Loma | history |  |  |
| Evening | Sunset from the Toronto Islands |  | Toronto Islands | nature |  |  |
| Evening | A show in the Entertainment District |  | Downtown | cities |  | new |
| Night | ⚑ A Raptors or Leafs game |  | Downtown | cities | Jan, Feb, Mar, Apr, Oct, Nov, Dec |  |

| Meal | Pick | Note | Area | Months | Changed |
| --- | --- | --- | --- | --- | --- |
| Breakfast | Pastries and coffee at St. Lawrence Market |  | Old Town |  | reworded from "St. Lawrence Market breakfast" |
| Breakfast | A double-double at Tim Hortons | Coffee with two creams, two sugars | Anywhere |  | new |
| Breakfast | Pancakes with Ontario maple syrup at a diner |  | Anywhere |  | new |
| Breakfast | A butter tart and coffee at a bakery |  | Anywhere |  | new |
| Breakfast | Coffee and a pastry in Kensington Market |  | Kensington-Chinatown |  | new |
| Lunch | A peameal bacon sandwich at St. Lawrence Market | Carousel Bakery made it famous | Old Town |  | reworded from "Peameal bacon sandwich lunch" |
| Lunch | Poutine at a chip truck or diner | Fries, cheese curds and gravy | Anywhere |  | new |
| Lunch | Jerk chicken and a roti at a Caribbean takeout |  | Anywhere |  | new |
| Lunch | A shawarma wrap from a Middle Eastern shop |  | Anywhere |  | new |
| Lunch | Dim sum on Spadina in Chinatown |  | Kensington-Chinatown |  | new |
| Lunch | A street-meat hot dog from a downtown cart |  | Downtown |  | new |
| Lunch | A table over the Horseshoe Falls at Table Rock |  | Niagara Falls |  | new |
| Dinner | Hand-pulled noodles and dumplings in Chinatown |  | Kensington-Chinatown |  | reworded from "Dinner in Chinatown or Little Italy" |
| Dinner | Butter chicken and naan at an Indian restaurant |  | Anywhere |  | new |
| Dinner | Pho at a Vietnamese noodle house |  | Anywhere |  | new |
| Dinner | A burger and an Ontario craft beer at a pub |  | Anywhere |  | new |
| Dinner | Craft beer and pub plates in the Distillery District |  | Distillery District |  | new |
| Dinner | A steakhouse on King Street West |  | Downtown |  | new |

## Buenos Aires (14 sights, 18 meals)

**Areas:** Palermo, Recoleta, Microcentro, San Telmo, La Boca, Puerto Madero, Tigre

| Time | Sight | Note | Area | Style | Months | Changed |
| --- | --- | --- | --- | --- | --- | --- |
| Early morning | Puerto Madero at sunrise |  | Puerto Madero | cities |  |  |
| Morning | Recoleta Cemetery |  | Recoleta | history |  |  |
| Morning | Plaza de Mayo and the Casa Rosada |  | Microcentro | history |  |  |
| Morning | Day trip to the Tigre Delta (day trip) | An hour by train, then a boat | Tigre | nature |  | new |
| Late morning | Teatro Colón tour |  | Microcentro | history |  |  |
| Late morning | El Ateneo, a bookshop in an old theatre |  | Recoleta | cities |  |  |
| Midday | Café Tortoni, the city's oldest café |  | Microcentro | cities |  | new |
| Afternoon | La Boca's Caminito | Stick to Caminito's streets | La Boca | cities |  |  |
| Afternoon | San Telmo's Sunday fair | Sundays | San Telmo | cities |  |  |
| Afternoon | Palermo's parks and rose garden |  | Palermo | nature |  |  |
| Afternoon | MALBA museum |  | Palermo | cities |  |  |
| Afternoon | Jacarandas in bloom in Palermo's parks |  | Palermo | nature | Nov | new |
| Evening | A tango show |  | San Telmo | cities |  |  |
| Night | Late-night bars in Palermo Soho |  | Palermo | cities |  |  |

| Meal | Pick | Note | Area | Months | Changed |
| --- | --- | --- | --- | --- | --- |
| Breakfast | Medialunas and café con leche at a café | Order them de manteca, with butter | Anywhere |  | new |
| Breakfast | A tostado of ham and cheese at a café |  | Anywhere |  | new |
| Breakfast | Facturas from a panadería | Pastries filled with dulce de leche | Anywhere |  | new |
| Breakfast | Coffee and medialunas at La Biela in Recoleta |  | Recoleta |  | new |
| Breakfast | Specialty coffee and pastries in Palermo |  | Palermo |  | new |
| Lunch | Empanadas from a neighborhood shop | Try the knife-cut beef ones | Anywhere |  | reworded from "Empanadas lunch" |
| Lunch | Choripán from a street grill | Sausage in bread with chimichurri | Anywhere |  | new |
| Lunch | Milanesa with fries at a bodegón | A bodegón is an old-school canteen | Anywhere |  | new |
| Lunch | Fugazzeta at Pizzería Güerrín on Corrientes | Eat it standing at the counter | Microcentro |  | new |
| Lunch | Food stalls in the Mercado de San Telmo |  | San Telmo |  | new |
| Lunch | A menú ejecutivo at a Palermo bistro | A set main, drink and dessert | Palermo |  | new |
| Lunch | A riverside parrilla on Tigre's Paseo Victorica |  | Tigre |  | new |
| Dinner | Bife de chorizo at a parrilla | Order it jugoso for medium-rare | Anywhere |  | reworded from "Steak dinner at a parrilla" |
| Dinner | Sorrentinos or ñoquis at a bodegón | Ñoquis on the 29th, for luck | Anywhere |  | new |
| Dinner | Malbec and a picada of cheese and salami |  | Anywhere |  | new |
| Dinner | A Palermo Soho parrilla | Book ahead at the famous ones | Palermo |  | new |
| Dinner | Old-school bodegón dishes in San Telmo |  | San Telmo |  | new |
| Dinner | Steak or seafood on Puerto Madero's docks |  | Puerto Madero |  | new |
