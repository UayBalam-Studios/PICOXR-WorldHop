# Chupi's ideas: the draft for review (D57)

`app/src/main/assets/finder/ideas.json` holds Chupi's premade suggestions for offline Plan my trip: 799 things to do for the guide's 60 places, 12–16 each. The app turns them into day-by-day plans with no network (`GuidePlanner`): Day 1 wants an afternoon and an evening idea, each full day a morning, an afternoon and an evening, and the last day a morning before the trip home. A week wants more ideas than a place has, so they're spread out: every day gets one before any gets two, about two a day for a week. A seasonal idea (months given) only shows on days in those months.

They're Claude's draft from general travel knowledge, for your review, as the guide was. The rules the app checks (`IdeasCodec`): one line a title of at most 60 characters, a note of at most 40, a time of day, a style, and months only for seasonal ideas. Each place also has at least 4 morning, 4 afternoon and 3 evening ideas that aren't seasonal, and at most a third seasonal. `build_ideas.py` (the session's scratchpad) checked them before writing.

## ⚑ Check these first

- **Tijuana:** Lunch at Telefónica Gastro Park's food trucks. Food parks open and close; check it's still there.
- **Tijuana:** Craft beer tasting in Plaza Fiesta. The bars there change often.
- **Lake Tahoe:** Thunderbird Lodge tour. Tours run only part of the year; the months are a guess.
- **Shenzhen:** Sea World Shekou at night. May be too obscure for visitors.
- **Los Cabos:** Art Walk in San José del Cabo. Runs on Thursdays, roughly November to June.
- **Kuala Lumpur:** KL Forest Eco Park's canopy walk. The canopy walk has closed for repairs before.
- **Nairobi:** Masai Mara for the Great Migration. A long drive or a flight, more than a day trip.

## Seattle (13)

| Slot | Idea | Note | Style | Months |
| --- | --- | --- | --- | --- |
| Early morning | Sunrise over Elliott Bay from Kerry Park | Mount Rainier on a clear day | cities |  |
| Morning | Pike Place Market as the stalls open | Fish, flowers and first coffee | food |  |
| Morning | Ferry across Puget Sound to Bainbridge Island | Skyline views on the way back | nature |  |
| Late morning | Chihuly Garden and Glass at Seattle Center |  | cities |  |
| Late morning | Discovery Park loop to the lighthouse |  | nature |  |
| Midday | Space Needle's glass floor and views |  | cities |  |
| Midday | Seafood lunch on the waterfront piers |  | food |  |
| Afternoon | Museum of Pop Culture beside the Needle |  | cities |  |
| Afternoon | Ballard Locks and the fish ladder | Salmon run July to September | nature |  |
| Afternoon | Kayak Lake Union past the houseboats |  | nature | Jun, Jul, Aug, Sep |
| Evening | Sunset at Gas Works Park | Skyline across Lake Union | cities |  |
| Evening | Dinner and craft beer in Capitol Hill |  | food |  |
| Night | Underground Tour of old Pioneer Square | The city buried in 1889 | history |  |

## Tijuana (12)

| Slot | Idea | Note | Style | Months |
| --- | --- | --- | --- | --- |
| Morning | Breakfast tacos on Avenida Revolución |  | food |  |
| Morning | Mercado Hidalgo's chilies, candy and fruit |  | food |  |
| Late morning | Centro Cultural Tijuana and its dome theater |  | cities |  |
| Late morning | The Tijuana Arch and the old downtown |  | history |  |
| Morning | Day trip to Valle de Guadalupe's wineries | About 90 minutes south | food |  |
| Midday | ⚑ Lunch at Telefónica Gastro Park's food trucks |  | food |  |
| Afternoon | Playas de Tijuana and the border fence by the sea |  | beaches |  |
| Afternoon | Pasaje Rodríguez's murals and small galleries |  | cities |  |
| Afternoon | ⚑ Craft beer tasting in Plaza Fiesta |  | food |  |
| Evening | Caesar salad where it was born, at Caesar's |  | food |  |
| Evening | Sunset on the Playas boardwalk |  | beaches |  |
| Night | Live music and mezcal along Sexta Street |  | cities |  |

## Los Angeles (13)

| Slot | Idea | Note | Style | Months |
| --- | --- | --- | --- | --- |
| Early morning | Griffith Park trail at sunrise | Hollywood Sign views | nature |  |
| Morning | Breakfast at the Original Farmers Market |  | food |  |
| Late morning | The Getty Center's gardens and galleries | Views over the city | cities |  |
| Late morning | Walk of Fame and the TCL Chinese Theatre |  | cities |  |
| Morning | Bike the beach path from Santa Monica to Venice |  | beaches |  |
| Midday | Tacos at Grand Central Market downtown |  | food |  |
| Afternoon | Walt Disney Concert Hall and The Broad |  | cities |  |
| Afternoon | Sun and surf at Malibu's Zuma Beach |  | beaches |  |
| Afternoon | Studio tour in Burbank or Universal City |  | cities |  |
| Evening | Sunset at the Santa Monica Pier |  | beaches |  |
| Evening | Korean barbecue in Koreatown |  | food |  |
| Night | Griffith Observatory's telescopes after dark |  | nature |  |
| Night | Jazz or comedy on the Sunset Strip |  | cities |  |

## Paris (13)

| Slot | Idea | Note | Style | Months |
| --- | --- | --- | --- | --- |
| Early morning | Montmartre's quiet streets before the crowds | Sacré-Cœur at first light | history |  |
| Morning | Croissants and coffee at a corner bakery |  | food |  |
| Morning | The Louvre as it opens | Start with the Denon wing | history |  |
| Morning | Day trip to Versailles' palace and gardens | Go early | history |  |
| Late morning | Sainte-Chapelle's stained glass |  | history |  |
| Late morning | Musée d'Orsay's Impressionists |  | cities |  |
| Midday | Picnic in the Luxembourg Gardens |  | nature |  |
| Midday | Lunch at a bistro in Saint-Germain |  | food |  |
| Afternoon | Walk the Seine from Notre-Dame to the Eiffel Tower |  | cities |  |
| Afternoon | Le Marais, falafel and the Place des Vosges |  | cities |  |
| Evening | Seine river cruise at dusk |  | cities |  |
| Evening | The Eiffel Tower lit up from the Trocadéro |  | cities |  |
| Night | Wine bar by the Canal Saint-Martin |  | food |  |

## London (13)

| Slot | Idea | Note | Style | Months |
| --- | --- | --- | --- | --- |
| Early morning | Thames path at sunrise by Tower Bridge |  | cities |  |
| Morning | Breakfast at Borough Market |  | food |  |
| Morning | Tower of London and the Crown Jewels |  | history |  |
| Late morning | British Museum and the Rosetta Stone | Free to enter | history |  |
| Late morning | Changing of the Guard at Buckingham Palace | Check which days it runs | history |  |
| Midday | Picnic in Hyde Park or Regent's Park |  | nature |  |
| Afternoon | Westminster Abbey and Big Ben |  | history |  |
| Afternoon | Tate Modern and the Millennium Bridge |  | cities |  |
| Afternoon | Camden Market's food and stalls |  | food |  |
| Afternoon | Kew Gardens in spring bloom |  | nature | Apr, May |
| Evening | Sunset from Primrose Hill |  | nature |  |
| Evening | A West End show |  | cities |  |
| Night | Pub supper in Covent Garden |  | food |  |

## Dubai (13)

| Slot | Idea | Note | Style | Months |
| --- | --- | --- | --- | --- |
| Early morning | Sunrise drive to the desert dunes |  | nature |  |
| Morning | Abra boat across Dubai Creek to the old souks |  | history |  |
| Morning | Gold and spice souks in Deira |  | cities |  |
| Late morning | Al Fahidi's wind towers and old lanes |  | history |  |
| Late morning | Jumeirah Mosque and Jumeirah Beach |  | history |  |
| Midday | Lunch in the Dubai Mall |  | food |  |
| Afternoon | Burj Khalifa's observation decks | Book a slot near sunset | cities |  |
| Afternoon | Museum of the Future |  | cities |  |
| Afternoon | Kite Beach swim with Burj Al Arab views |  | beaches |  |
| Evening | Dubai Fountain show below the Burj Khalifa |  | cities |  |
| Evening | Desert camp dinner under the stars |  | nature |  |
| Night | Dubai Marina walk and dinner |  | food |  |
| Night | Souk Madinat Jumeirah by night |  | cities |  |

## Tokyo (14)

| Slot | Idea | Note | Style | Months |
| --- | --- | --- | --- | --- |
| Early morning | Sunrise at Senso-ji, then Nakamise street | Before the crowds | history |  |
| Morning | Breakfast at Tsukiji Outer Market |  | food |  |
| Morning | Meiji Shrine's forest paths |  | history |  |
| Late morning | Day trip to Kamakura's Great Buddha |  | history |  |
| Late morning | teamLab's digital art museum |  | cities |  |
| Midday | Hanami picnic in Shinjuku Gyoen |  | nature | Mar, Apr |
| Midday | Ramen lunch in a Shinjuku side street |  | food |  |
| Afternoon | Harajuku's Takeshita Street and Omotesando |  | cities |  |
| Afternoon | Yanaka's old temples and alleys |  | history |  |
| Afternoon | Akihabara's arcades and electronics |  | cities |  |
| Afternoon | Autumn leaves in Rikugien Garden |  | nature | Nov, Dec |
| Evening | Shibuya Crossing at night from above |  | cities |  |
| Evening | Izakaya dinner under the Yurakucho tracks |  | food |  |
| Night | Night views from Tokyo Skytree or Shibuya Sky |  | cities |  |

## Kuala Lumpur (13)

| Slot | Idea | Note | Style | Months |
| --- | --- | --- | --- | --- |
| Early morning | Batu Caves before the heat | 272 rainbow steps | history |  |
| Morning | Roti canai breakfast at a mamak stall |  | food |  |
| Morning | ⚑ KL Forest Eco Park's canopy walk |  | nature |  |
| Late morning | Islamic Arts Museum Malaysia |  | history |  |
| Late morning | Merdeka Square's colonial buildings |  | history |  |
| Midday | Nasi lemak lunch in Kampung Baru |  | food |  |
| Afternoon | Petronas Towers' skybridge |  | cities |  |
| Afternoon | KLCC Park and the aquarium next door |  | cities |  |
| Afternoon | Thean Hou Temple's lanterns |  | history |  |
| Evening | Jalan Alor's street food at dusk |  | food |  |
| Evening | Sunset from the KL Tower |  | cities |  |
| Night | Rooftop bar facing the Petronas Towers |  | cities |  |
| Night | Petaling Street's night market |  | food |  |

## Istanbul (13)

| Slot | Idea | Note | Style | Months |
| --- | --- | --- | --- | --- |
| Early morning | The Blue Mosque at first light | Outside prayer times | history |  |
| Morning | Simit and tea on the Galata Bridge |  | food |  |
| Morning | Hagia Sophia |  | history |  |
| Late morning | Topkapı Palace and its harem |  | history |  |
| Late morning | The Basilica Cistern's columns underground |  | history |  |
| Midday | Grand Bazaar wander and lunch |  | food |  |
| Afternoon | Spice Bazaar and the Süleymaniye Mosque |  | history |  |
| Afternoon | Bosphorus ferry to the Asian side |  | cities |  |
| Afternoon | Kadıköy's market and seaside promenade |  | food |  |
| Afternoon | Tulips in Emirgan Park |  | nature | Apr |
| Evening | Sunset from Galata Tower |  | cities |  |
| Evening | Meze dinner in Karaköy |  | food |  |
| Night | Rooftop views over the Golden Horn |  | cities |  |

## Singapore (13)

| Slot | Idea | Note | Style | Months |
| --- | --- | --- | --- | --- |
| Early morning | Singapore Botanic Gardens at sunrise | The orchid garden too | nature |  |
| Morning | Kaya toast breakfast at a kopitiam |  | food |  |
| Morning | Gardens by the Bay's Cloud Forest |  | nature |  |
| Late morning | Chinatown's Buddha Tooth Relic Temple |  | history |  |
| Late morning | Little India's temples and spice shops |  | history |  |
| Midday | Hawker lunch at Maxwell or Lau Pa Sat |  | food |  |
| Afternoon | Marina Bay Sands SkyPark views |  | cities |  |
| Afternoon | Sentosa's beaches and cable car |  | beaches |  |
| Afternoon | National Gallery Singapore |  | cities |  |
| Evening | Supertree light show at Gardens by the Bay |  | cities |  |
| Evening | Chili crab dinner on the East Coast |  | food |  |
| Night | Clarke Quay's riverside bars |  | cities |  |
| Night | Night Safari at the zoo |  | nature |  |

## Chicago (13)

| Slot | Idea | Note | Style | Months |
| --- | --- | --- | --- | --- |
| Early morning | Lakefront Trail at sunrise |  | nature |  |
| Morning | Breakfast at a classic Loop diner |  | food |  |
| Morning | Art Institute of Chicago |  | cities |  |
| Late morning | Architecture river cruise |  | cities |  |
| Late morning | Millennium Park and Cloud Gate |  | cities |  |
| Midday | Deep-dish pizza lunch |  | food |  |
| Afternoon | Navy Pier and the lakefront |  | cities |  |
| Afternoon | Field Museum and the Museum Campus |  | history |  |
| Afternoon | Skydeck's glass ledge at Willis Tower |  | cities |  |
| Afternoon | A Cubs game at Wrigley Field |  | cities | Apr, May, Jun, Jul, Aug, Sep |
| Evening | Sunset from 360 Chicago |  | cities |  |
| Evening | Dinner on the West Loop's restaurant row |  | food |  |
| Night | Blues or jazz at a club |  | cities |  |

## Beijing (12)

| Slot | Idea | Note | Style | Months |
| --- | --- | --- | --- | --- |
| Early morning | Tai chi in the Temple of Heaven's park |  | history |  |
| Morning | Jianbing breakfast from a street stall |  | food |  |
| Morning | The Forbidden City | Enter by the Meridian Gate | history |  |
| Late morning | Day trip to the Great Wall at Mutianyu |  | history |  |
| Late morning | Tiananmen Square |  | history |  |
| Midday | Lunch in the hutongs near Nanluoguxiang |  | food |  |
| Afternoon | Jingshan Park's view over the palace roofs |  | history |  |
| Afternoon | Summer Palace and Kunming Lake |  | history |  |
| Afternoon | 798 Art District's galleries |  | cities |  |
| Evening | Peking duck dinner |  | food |  |
| Evening | Houhai Lake at dusk |  | cities |  |
| Night | Wangfujing's night food street |  | food |  |

## Amsterdam (13)

| Slot | Idea | Note | Style | Months |
| --- | --- | --- | --- | --- |
| Early morning | Canal walk at dawn along the Prinsengracht |  | cities |  |
| Morning | Rijksmuseum's Dutch masters |  | history |  |
| Morning | Bike through the Vondelpark |  | nature |  |
| Late morning | Van Gogh Museum | Book ahead | cities |  |
| Late morning | Anne Frank House | Tickets go fast | history |  |
| Midday | Lunch at the Foodhallen |  | food |  |
| Afternoon | The Jordaan's lanes and brown cafés |  | cities |  |
| Afternoon | Canal cruise from Centraal |  | cities |  |
| Afternoon | Keukenhof's tulip fields |  | nature | Mar, Apr, May |
| Afternoon | NDSM wharf by free ferry |  | cities |  |
| Evening | Indonesian rijsttafel dinner |  | food |  |
| Evening | Sunset from the A'DAM Lookout |  | cities |  |
| Night | Live music at Paradiso or Melkweg |  | cities |  |

## Atlanta (12)

| Slot | Idea | Note | Style | Months |
| --- | --- | --- | --- | --- |
| Early morning | Morning walk on the BeltLine Eastside Trail |  | cities |  |
| Morning | Biscuits for breakfast |  | food |  |
| Morning | Martin Luther King Jr. National Historical Park |  | history |  |
| Late morning | Georgia Aquarium |  | cities |  |
| Late morning | World of Coca-Cola |  | cities |  |
| Midday | Lunch at Ponce City Market |  | food |  |
| Afternoon | Atlanta Botanical Garden |  | nature |  |
| Afternoon | Center for Civil and Human Rights |  | history |  |
| Afternoon | High Museum of Art |  | cities |  |
| Evening | Fried chicken dinner |  | food |  |
| Evening | Sunset from the Ponce City Market rooftop |  | cities |  |
| Night | Live music in Little Five Points |  | cities |  |

## Dallas–Fort Worth (13)

| Slot | Idea | Note | Style | Months |
| --- | --- | --- | --- | --- |
| Early morning | Sunrise walk around White Rock Lake |  | nature |  |
| Morning | Breakfast tacos |  | food |  |
| Morning | The Sixth Floor Museum at Dealey Plaza |  | history |  |
| Late morning | Fort Worth Stockyards' cattle drive |  | history |  |
| Late morning | Dallas Arboretum |  | nature |  |
| Midday | Barbecue lunch |  | food |  |
| Afternoon | Dallas Museum of Art and the Arts District |  | cities |  |
| Afternoon | Klyde Warren Park |  | cities |  |
| Afternoon | AT&T Stadium tour in Arlington |  | cities |  |
| Evening | Steak dinner in Fort Worth |  | food |  |
| Evening | Sunset from Reunion Tower |  | cities |  |
| Night | Live music in Deep Ellum |  | cities |  |
| Night | Rodeo night at the Stockyards |  | history |  |

## Delhi (13)

| Slot | Idea | Note | Style | Months |
| --- | --- | --- | --- | --- |
| Early morning | Lodhi Garden at sunrise |  | nature |  |
| Early morning | Day trip to Agra's Taj Mahal | Leave before dawn | history |  |
| Morning | Red Fort |  | history |  |
| Morning | Jama Masjid and the lanes of Chandni Chowk |  | history |  |
| Late morning | Humayun's Tomb |  | history |  |
| Late morning | Qutub Minar |  | history |  |
| Midday | Parathas in Chandni Chowk |  | food |  |
| Afternoon | India Gate and Kartavya Path |  | history |  |
| Afternoon | Lotus Temple |  | history |  |
| Afternoon | Dilli Haat's crafts and food |  | food |  |
| Evening | Sound and light show at the Red Fort |  | history |  |
| Evening | Dinner in Hauz Khas Village |  | food |  |
| Night | Akshardham's evening water show |  | history |  |

## Denver (15)

| Slot | Idea | Note | Style | Months |
| --- | --- | --- | --- | --- |
| Early morning | Red Rocks Amphitheatre at sunrise |  | nature |  |
| Morning | Breakfast burrito |  | food |  |
| Morning | Foothills hike above Golden |  | nature |  |
| Morning | Day trip to Rocky Mountain National Park |  | nature |  |
| Morning | Skiing at a resort off I-70 |  | snow | Jan, Feb, Mar, Dec |
| Late morning | Denver Art Museum |  | cities |  |
| Late morning | Colorado State Capitol and Civic Center |  | history |  |
| Midday | Lunch at Union Station |  | food |  |
| Afternoon | Larimer Square and LoDo |  | cities |  |
| Afternoon | Denver Botanic Gardens |  | nature |  |
| Afternoon | Brewery tour in RiNo |  | food |  |
| Evening | Sunset over the Rockies from Lookout Mountain |  | nature |  |
| Evening | Dinner in the Highlands |  | food |  |
| Evening | A concert at Red Rocks |  | cities | May, Jun, Jul, Aug, Sep |
| Night | Comedy or jazz downtown |  | cities |  |

## Guangzhou (12)

| Slot | Idea | Note | Style | Months |
| --- | --- | --- | --- | --- |
| Early morning | Morning tai chi in Yuexiu Park |  | history |  |
| Morning | Dim sum breakfast at a teahouse |  | food |  |
| Morning | Chen Clan Ancestral Hall |  | history |  |
| Late morning | Shamian Island's colonial streets |  | history |  |
| Late morning | Guangdong Museum |  | history |  |
| Midday | Cantonese lunch in Xiguan |  | food |  |
| Afternoon | Canton Tower views |  | cities |  |
| Afternoon | Huacheng Square and the opera house |  | cities |  |
| Afternoon | Baiyun Mountain |  | nature |  |
| Evening | Pearl River night cruise |  | cities |  |
| Evening | Dinner on Beijing Road |  | food |  |
| Night | Canton Tower lit up from the river |  | cities |  |

## Madrid (14)

| Slot | Idea | Note | Style | Months |
| --- | --- | --- | --- | --- |
| Early morning | Retiro Park at sunrise |  | nature |  |
| Morning | Churros and chocolate at San Ginés |  | food |  |
| Morning | Prado Museum |  | history |  |
| Morning | Day trip to Toledo |  | history |  |
| Morning | El Rastro flea market | Sunday mornings only | cities |  |
| Late morning | Royal Palace of Madrid |  | history |  |
| Late morning | Reina Sofía and Guernica |  | cities |  |
| Midday | Lunch at Mercado de San Miguel |  | food |  |
| Afternoon | Plaza Mayor and the old town |  | history |  |
| Afternoon | Thyssen-Bornemisza Museum |  | cities |  |
| Afternoon | Gran Vía's shops and rooftops |  | cities |  |
| Evening | Sunset at the Temple of Debod |  | history |  |
| Evening | Tapas crawl in La Latina |  | food |  |
| Night | Flamenco show |  | cities |  |

## Seoul (15)

| Slot | Idea | Note | Style | Months |
| --- | --- | --- | --- | --- |
| Early morning | Gyeongbokgung Palace as it opens |  | history |  |
| Morning | Bukchon Hanok Village |  | history |  |
| Morning | Breakfast at Gwangjang Market |  | food |  |
| Morning | DMZ tour, booked ahead |  | history |  |
| Late morning | National Museum of Korea |  | history |  |
| Late morning | Changdeokgung and its Secret Garden |  | history |  |
| Midday | Bibimbap lunch |  | food |  |
| Afternoon | Insadong's tea houses and crafts |  | cities |  |
| Afternoon | Hike up Namsan to N Seoul Tower |  | nature |  |
| Afternoon | Han River park by bike |  | nature |  |
| Afternoon | Cherry blossoms along Yeouido |  | nature | Apr |
| Afternoon | Autumn leaves in the palace gardens |  | nature | Oct, Nov |
| Evening | Korean barbecue dinner |  | food |  |
| Evening | Myeongdong's street food |  | food |  |
| Night | Hongdae's music and nightlife |  | cities |  |

## Shanghai (13)

| Slot | Idea | Note | Style | Months |
| --- | --- | --- | --- | --- |
| Early morning | The Bund at sunrise |  | cities |  |
| Morning | Xiaolongbao breakfast |  | food |  |
| Morning | Yu Garden and the old town |  | history |  |
| Morning | Day trip to Zhujiajiao water town |  | history |  |
| Late morning | Shanghai Museum |  | history |  |
| Late morning | Jade Buddha Temple |  | history |  |
| Midday | Lunch in the former French Concession |  | food |  |
| Afternoon | Tianzifang's lanes and shops |  | cities |  |
| Afternoon | Shanghai Tower's observation deck |  | cities |  |
| Afternoon | Nanjing Road's walking street |  | cities |  |
| Evening | Huangpu River cruise |  | cities |  |
| Evening | The Pudong skyline from the Bund at night |  | cities |  |
| Night | Jazz at the Peace Hotel |  | cities |  |

## Shenzhen (12)

| Slot | Idea | Note | Style | Months |
| --- | --- | --- | --- | --- |
| Early morning | Sunrise in Lianhuashan Park |  | nature |  |
| Morning | Dim sum breakfast |  | food |  |
| Morning | OCT Loft's galleries and cafés |  | cities |  |
| Late morning | Splendid China Folk Village |  | history |  |
| Late morning | Huaqiangbei's electronics markets |  | cities |  |
| Midday | Lunch in Dongmen |  | food |  |
| Afternoon | Shenzhen Bay Park by bike |  | nature |  |
| Afternoon | Dafen Oil Painting Village |  | cities |  |
| Afternoon | Dameisha Beach |  | beaches |  |
| Evening | Ping An Finance Centre's sky deck at dusk |  | cities |  |
| Evening | Seafood dinner in Shekou |  | food |  |
| Night | ⚑ Sea World Shekou at night |  | cities |  |

## Cancún (13)

| Slot | Idea | Note | Style | Months |
| --- | --- | --- | --- | --- |
| Early morning | Sunrise swim at Playa Delfines |  | beaches |  |
| Morning | Day trip to Chichén Itzá |  | history |  |
| Morning | Isla Mujeres by ferry |  | beaches |  |
| Late morning | Snorkel the reef at Puerto Morelos |  | beaches |  |
| Late morning | Swim in a cenote near Puerto Morelos |  | nature |  |
| Midday | Cochinita pibil lunch downtown |  | food |  |
| Afternoon | Snorkel the underwater museum, MUSA |  | beaches |  |
| Afternoon | El Rey ruins in the Hotel Zone |  | history |  |
| Afternoon | Mayan Museum of Cancún |  | history |  |
| Afternoon | Swim with whale sharks | From Holbox or Isla Mujeres | nature | Jun, Jul, Aug, Sep |
| Evening | Sunset on the lagoon side |  | beaches |  |
| Evening | Dinner at Parque de las Palapas |  | food |  |
| Night | Live music on the Hotel Zone strip |  | cities |  |

## Los Cabos (13)

| Slot | Idea | Note | Style | Months |
| --- | --- | --- | --- | --- |
| Early morning | Sunrise walk on Medano Beach |  | beaches |  |
| Morning | Boat to El Arco and Lover's Beach |  | beaches |  |
| Morning | Snorkel at Chileno or Santa María Bay |  | beaches |  |
| Late morning | San José del Cabo's old town and mission church |  | history |  |
| Late morning | Day trip to Cabo Pulmo's reef |  | nature |  |
| Midday | Fish tacos lunch |  | food |  |
| Afternoon | Whale watching boat | December to April | nature | Jan, Feb, Mar, Apr, Dec |
| Afternoon | Camel or ATV ride on the desert coast |  | nature |  |
| Afternoon | Beach afternoon at Playa Santa María |  | beaches |  |
| Afternoon | Todos Santos' galleries and old town | An hour north | cities |  |
| Evening | Sunset sail around Land's End |  | beaches |  |
| Evening | ⚑ Art Walk in San José del Cabo | On Thursday evenings | cities |  |
| Night | Dinner and nightlife in Cabo San Lucas |  | food |  |

## Puerto Vallarta (13)

| Slot | Idea | Note | Style | Months |
| --- | --- | --- | --- | --- |
| Early morning | Malecón sunrise walk |  | cities |  |
| Morning | Boat to Yelapa and its waterfall |  | nature |  |
| Morning | Snorkel at Los Arcos |  | beaches |  |
| Late morning | Vallarta Botanical Garden |  | nature |  |
| Late morning | Zip-lining in the Sierra Madre |  | nature |  |
| Midday | Lunch on Playa Los Muertos |  | food |  |
| Afternoon | Old town and the Church of Guadalupe |  | history |  |
| Afternoon | The Romantic Zone's galleries |  | cities |  |
| Afternoon | Las Caletas or Majahuitas beaches by boat |  | beaches |  |
| Afternoon | Whale watching in Banderas Bay | December to March | nature | Jan, Feb, Mar, Dec |
| Evening | Sunset on the Malecón |  | cities |  |
| Evening | Street tacos in the Romantic Zone |  | food |  |
| Night | Dinner and music by the river |  | food |  |

## Honolulu (13)

| Slot | Idea | Note | Style | Months |
| --- | --- | --- | --- | --- |
| Early morning | Diamond Head crater hike at sunrise |  | nature |  |
| Morning | Snorkel Hanauma Bay | Reserve a time ahead | beaches |  |
| Morning | Pearl Harbor and the USS Arizona Memorial |  | history |  |
| Late morning | Surf lesson at Waikiki |  | beaches |  |
| Late morning | Iolani Palace |  | history |  |
| Midday | Poke and plate lunch |  | food |  |
| Afternoon | North Shore beaches and shrimp trucks |  | beaches |  |
| Afternoon | Manoa Falls trail |  | nature |  |
| Afternoon | Bishop Museum |  | history |  |
| Afternoon | Big-wave watching on the North Shore |  | beaches | Jan, Feb, Nov, Dec |
| Evening | Sunset at Ala Moana Beach Park |  | beaches |  |
| Evening | Luau dinner with hula |  | cities |  |
| Night | Live Hawaiian music in Waikiki |  | cities |  |

## Bali (12)

| Slot | Idea | Note | Style | Months |
| --- | --- | --- | --- | --- |
| Early morning | Sunrise trek up Mount Batur |  | nature |  |
| Morning | Tegallalang's rice terraces |  | nature |  |
| Morning | Ubud's Monkey Forest |  | nature |  |
| Late morning | Tirta Empul's holy springs |  | history |  |
| Late morning | Ubud Palace and market |  | history |  |
| Midday | Babi guling or nasi campur lunch |  | food |  |
| Afternoon | Surf lesson at Kuta or Canggu |  | beaches |  |
| Afternoon | Uluwatu Temple on its cliff |  | history |  |
| Afternoon | Spa afternoon in Ubud |  | cities |  |
| Evening | Kecak fire dance at Uluwatu |  | history |  |
| Evening | Sunset at Tanah Lot temple |  | history |  |
| Night | Seafood dinner on Jimbaran Beach |  | food |  |

## Phuket (12)

| Slot | Idea | Note | Style | Months |
| --- | --- | --- | --- | --- |
| Early morning | The Big Buddha at sunrise |  | history |  |
| Morning | Boat to the Phi Phi Islands |  | beaches |  |
| Morning | Phang Nga Bay and James Bond Island |  | nature |  |
| Late morning | Old Phuket Town's Sino-Portuguese streets |  | history |  |
| Late morning | Snorkel at Coral Island |  | beaches |  |
| Midday | Thai lunch at a beach shack |  | food |  |
| Afternoon | Kata or Karon Beach afternoon |  | beaches |  |
| Afternoon | An elephant sanctuary with no riding |  | nature |  |
| Afternoon | Wat Chalong temple |  | history |  |
| Evening | Sunset at Promthep Cape |  | nature |  |
| Evening | Phuket Weekend Night Market |  | food |  |
| Night | Bangla Road's nightlife in Patong |  | cities |  |

## Rio de Janeiro (13)

| Slot | Idea | Note | Style | Months |
| --- | --- | --- | --- | --- |
| Early morning | Sunrise at Arpoador rock |  | beaches |  |
| Morning | Christ the Redeemer by the cog train |  | history |  |
| Morning | Botanical Garden |  | nature |  |
| Late morning | Tijuca Forest's waterfalls |  | nature |  |
| Late morning | Selarón Steps and Lapa |  | cities |  |
| Midday | Feijoada lunch | Traditionally on Saturdays | food |  |
| Afternoon | Copacabana and Ipanema beaches |  | beaches |  |
| Afternoon | Sugarloaf Mountain cable car |  | cities |  |
| Afternoon | Santa Teresa's tram and studios |  | cities |  |
| Afternoon | Carnival parade at the Sambadrome |  | cities | Feb, Mar |
| Evening | Sunset from Sugarloaf |  | cities |  |
| Evening | Churrascaria dinner |  | food |  |
| Night | Samba in Lapa |  | cities |  |

## Sydney (14)

| Slot | Idea | Note | Style | Months |
| --- | --- | --- | --- | --- |
| Early morning | Bondi to Coogee coastal walk at sunrise |  | nature |  |
| Morning | Sydney Opera House tour |  | cities |  |
| Morning | Royal Botanic Garden to Mrs Macquarie's Chair |  | nature |  |
| Morning | Day trip to the Blue Mountains |  | nature |  |
| Late morning | The Rocks' laneways and markets |  | history |  |
| Late morning | Ferry to Manly |  | beaches |  |
| Midday | Fish and chips at Watsons Bay |  | food |  |
| Afternoon | Swim at Bondi Beach |  | beaches |  |
| Afternoon | Taronga Zoo by ferry |  | nature |  |
| Afternoon | Art Gallery of New South Wales |  | cities |  |
| Evening | Harbour Bridge climb at dusk |  | cities |  |
| Evening | Dinner at Darling Harbour |  | food |  |
| Evening | New Year's Eve fireworks on the harbour |  | cities | Dec |
| Night | A show at the Sydney Opera House |  | cities |  |

## Barcelona (12)

| Slot | Idea | Note | Style | Months |
| --- | --- | --- | --- | --- |
| Early morning | Barceloneta beach at sunrise |  | beaches |  |
| Morning | Sagrada Família | Book ahead | history |  |
| Morning | Breakfast at La Boqueria |  | food |  |
| Late morning | Park Güell |  | history |  |
| Late morning | The Gothic Quarter and the cathedral |  | history |  |
| Midday | Tapas lunch in El Born |  | food |  |
| Afternoon | Casa Batlló and Passeig de Gràcia |  | cities |  |
| Afternoon | Picasso Museum |  | cities |  |
| Afternoon | Montjuïc's castle and gardens |  | nature |  |
| Evening | Sunset from the Bunkers del Carmel |  | cities |  |
| Evening | The Magic Fountain of Montjuïc |  | cities |  |
| Night | Late dinner and cava in Gràcia |  | food |  |

## Lisbon (14)

| Slot | Idea | Note | Style | Months |
| --- | --- | --- | --- | --- |
| Early morning | Sunrise at Miradouro da Senhora do Monte |  | cities |  |
| Morning | Pastéis de nata in Belém |  | food |  |
| Morning | Jerónimos Monastery |  | history |  |
| Morning | Day trip to Sintra's palaces |  | history |  |
| Late morning | Belém Tower |  | history |  |
| Late morning | São Jorge Castle |  | history |  |
| Midday | Lunch at the Time Out Market |  | food |  |
| Afternoon | Tram 28 through Alfama |  | cities |  |
| Afternoon | LX Factory's shops and cafés |  | cities |  |
| Afternoon | Oceanário de Lisboa |  | nature |  |
| Evening | Fado dinner in Alfama |  | cities |  |
| Evening | Sunset at Miradouro de Santa Catarina |  | cities |  |
| Night | Bairro Alto's bars |  | cities |  |
| Night | Santo António festival in the streets |  | cities | Jun |

## Vancouver (13)

| Slot | Idea | Note | Style | Months |
| --- | --- | --- | --- | --- |
| Early morning | Stanley Park seawall at sunrise |  | nature |  |
| Morning | Granville Island Public Market |  | food |  |
| Morning | Capilano Suspension Bridge |  | nature |  |
| Late morning | Museum of Anthropology at UBC |  | history |  |
| Late morning | Gastown's cobbled streets |  | history |  |
| Midday | Sushi lunch downtown |  | food |  |
| Afternoon | Kayak False Creek |  | nature |  |
| Afternoon | Grouse Mountain gondola |  | nature |  |
| Afternoon | Kitsilano Beach |  | beaches |  |
| Afternoon | Skiing at Whistler or Grouse |  | snow | Jan, Feb, Mar, Dec |
| Evening | Sunset at English Bay |  | beaches |  |
| Evening | Dinner in Chinatown or on Main Street |  | food |  |
| Night | Craft beer in Brewery Creek |  | food |  |

## Reykjavík (14)

| Slot | Idea | Note | Style | Months |
| --- | --- | --- | --- | --- |
| Early morning | Hallgrímskirkja's tower views |  | cities |  |
| Morning | Golden Circle day trip |  | nature |  |
| Morning | Blue Lagoon soak |  | nature |  |
| Late morning | Harpa concert hall and the harbour |  | cities |  |
| Late morning | Whale watching from the Old Harbour |  | nature |  |
| Midday | Lamb soup or a hot dog for lunch |  | food |  |
| Afternoon | National Museum of Iceland |  | history |  |
| Afternoon | Sky Lagoon by the sea |  | nature |  |
| Afternoon | Reykjanes Peninsula's lava fields |  | nature |  |
| Evening | Northern lights tour | September to April | nature | Jan, Feb, Mar, Apr, Sep, Oct, Nov, Dec |
| Evening | Midnight sun walk by the Sun Voyager |  | nature | Jun, Jul |
| Evening | Seafood dinner at the harbour |  | food |  |
| Evening | Geothermal pool at dusk with locals |  | nature |  |
| Night | Laugavegur's cafés and bars |  | cities |  |

## Queenstown (14)

| Slot | Idea | Note | Style | Months |
| --- | --- | --- | --- | --- |
| Early morning | Sunrise over Lake Wakatipu |  | nature |  |
| Morning | Day trip to Milford Sound |  | nature |  |
| Morning | Skyline Gondola and luge |  | cities |  |
| Late morning | Bungy jump at Kawarau Bridge |  | nature |  |
| Late morning | Shotover jet boat |  | nature |  |
| Midday | Burger lunch in town |  | food |  |
| Afternoon | Wine tasting in Gibbston Valley |  | food |  |
| Afternoon | Arrowtown's gold-rush streets |  | history |  |
| Afternoon | Queenstown Hill walk |  | nature |  |
| Afternoon | Lake cruise on the TSS Earnslaw |  | nature |  |
| Afternoon | Skiing at Coronet Peak or The Remarkables |  | snow | Jun, Jul, Aug, Sep |
| Evening | Sunset from the Skyline deck |  | nature |  |
| Evening | Dinner on the lakefront |  | food |  |
| Night | Stargazing beyond the town lights |  | nature |  |

## Cusco (14)

| Slot | Idea | Note | Style | Months |
| --- | --- | --- | --- | --- |
| Early morning | Plaza de Armas at first light |  | history |  |
| Early morning | Rainbow Mountain trek | Leaves around 4 a.m. | nature |  |
| Morning | Day trip to Machu Picchu | Book trains and tickets ahead | history |  |
| Morning | Sacred Valley and Pisac market |  | history |  |
| Late morning | Qorikancha temple |  | history |  |
| Late morning | San Pedro Market |  | food |  |
| Midday | Lomo saltado lunch |  | food |  |
| Afternoon | Sacsayhuamán's stone walls |  | history |  |
| Afternoon | San Blas' artisan streets |  | cities |  |
| Afternoon | Moray and the Maras salt pans |  | history |  |
| Afternoon | Cusco Cathedral |  | history |  |
| Evening | Pisco sour at sunset over the plaza |  | food |  |
| Evening | Andean dinner with live music |  | food |  |
| Night | Stargazing above the Sacred Valley |  | nature |  |

## San José (12)

| Slot | Idea | Note | Style | Months |
| --- | --- | --- | --- | --- |
| Early morning | Birdwatching at dawn |  | nature |  |
| Morning | Day trip to Poás Volcano |  | nature |  |
| Morning | La Paz Waterfall Gardens |  | nature |  |
| Late morning | National Museum and the Plaza de la Democracia |  | history |  |
| Late morning | Coffee farm tour in the hills |  | food |  |
| Midday | Casado lunch at the Central Market |  | food |  |
| Afternoon | Gold Museum under the plaza |  | history |  |
| Afternoon | National Theatre |  | history |  |
| Afternoon | White-water rafting on the Pacuare |  | nature |  |
| Evening | Dinner in Barrio Escalante |  | food |  |
| Evening | Sunset from the hills of Escazú |  | nature |  |
| Night | Live music in Barrio Amón |  | cities |  |

## Nairobi (13)

| Slot | Idea | Note | Style | Months |
| --- | --- | --- | --- | --- |
| Early morning | Nairobi National Park game drive at dawn |  | nature |  |
| Morning | Sheldrick Elephant Orphanage |  | nature |  |
| Morning | Giraffe Centre |  | nature |  |
| Morning | ⚑ Masai Mara for the Great Migration |  | nature | Jul, Aug, Sep, Oct |
| Late morning | Karen Blixen Museum |  | history |  |
| Late morning | Nairobi National Museum |  | history |  |
| Midday | Nyama choma lunch |  | food |  |
| Afternoon | Kazuri bead workshop |  | cities |  |
| Afternoon | Maasai Market |  | cities |  |
| Afternoon | Ngong Hills walk |  | nature |  |
| Evening | Sunset from a rooftop in Westlands |  | cities |  |
| Evening | Dinner at a Kenyan restaurant |  | food |  |
| Night | Live music in Westlands |  | cities |  |

## Cape Town (13)

| Slot | Idea | Note | Style | Months |
| --- | --- | --- | --- | --- |
| Early morning | Lion's Head sunrise hike |  | nature |  |
| Morning | Table Mountain cable car |  | nature |  |
| Morning | Boulders Beach penguins |  | nature |  |
| Late morning | Cape Point and the Cape of Good Hope |  | nature |  |
| Late morning | Robben Island ferry |  | history |  |
| Midday | Lunch at the V&A Waterfront |  | food |  |
| Afternoon | Kirstenbosch Gardens |  | nature |  |
| Afternoon | Bo-Kaap's colourful streets |  | history |  |
| Afternoon | Wine tasting in Stellenbosch |  | food |  |
| Afternoon | Whale watching in Hermanus | June to November | nature | Jun, Jul, Aug, Sep, Oct, Nov |
| Evening | Sunset at Camps Bay |  | beaches |  |
| Evening | Dinner at the Waterfront |  | food |  |
| Night | Long Street's bars |  | cities |  |

## Banff (15)

| Slot | Idea | Note | Style | Months |
| --- | --- | --- | --- | --- |
| Early morning | Lake Louise at sunrise |  | nature |  |
| Morning | Moraine Lake by shuttle |  | nature | Jun, Jul, Aug, Sep |
| Morning | Banff Gondola up Sulphur Mountain |  | nature |  |
| Late morning | Johnston Canyon's falls |  | nature |  |
| Late morning | Icefields Parkway drive |  | nature |  |
| Late morning | Skiing at Sunshine Village or Lake Louise |  | snow | Jan, Feb, Mar, Apr, Dec |
| Midday | Lunch on Banff Avenue |  | food |  |
| Afternoon | Banff Upper Hot Springs |  | nature |  |
| Afternoon | Cave and Basin National Historic Site |  | history |  |
| Afternoon | Bow Falls and the Hoodoos trail |  | nature |  |
| Afternoon | Whyte Museum of the Canadian Rockies |  | history |  |
| Afternoon | Canoe on Lake Louise |  | nature | Jun, Jul, Aug, Sep |
| Evening | Sunset at Vermilion Lakes |  | nature |  |
| Evening | Dinner in Banff town |  | food |  |
| Night | Stargazing over the Rockies |  | nature |  |

## Salt Lake City (14)

| Slot | Idea | Note | Style | Months |
| --- | --- | --- | --- | --- |
| Early morning | Ensign Peak sunrise hike |  | nature |  |
| Morning | Temple Square |  | history |  |
| Morning | Natural History Museum of Utah |  | history |  |
| Late morning | Antelope Island's bison and salt flats |  | nature |  |
| Late morning | Red Butte Garden |  | nature |  |
| Midday | Lunch in Sugar House |  | food |  |
| Afternoon | Utah State Capitol |  | history |  |
| Afternoon | Great Salt Lake's shore at Saltair |  | nature |  |
| Afternoon | Park City's Main Street |  | cities |  |
| Afternoon | Skiing at Alta or Snowbird | About 40 minutes up the canyon | snow | Jan, Feb, Mar, Apr, Dec |
| Afternoon | Hiking in Big Cottonwood Canyon |  | nature | Jun, Jul, Aug, Sep |
| Evening | Sunset from the Capitol steps |  | cities |  |
| Evening | Dinner downtown |  | food |  |
| Night | A Utah Jazz game or a show |  | cities |  |

## Zurich (15)

| Slot | Idea | Note | Style | Months |
| --- | --- | --- | --- | --- |
| Early morning | Lake Zurich's promenade at sunrise |  | nature |  |
| Morning | Old Town and the Grossmünster |  | history |  |
| Morning | Swiss National Museum |  | history |  |
| Morning | Day trip to Lucerne |  | history |  |
| Late morning | Uetliberg hike above the city |  | nature |  |
| Late morning | Kunsthaus Zürich |  | cities |  |
| Midday | Rösti or fondue lunch |  | food |  |
| Afternoon | Bahnhofstrasse and Paradeplatz |  | cities |  |
| Afternoon | Lake boat cruise |  | nature |  |
| Afternoon | Lindt Home of Chocolate |  | food |  |
| Afternoon | Ski day trip to the Flumserberg |  | snow | Jan, Feb, Mar, Dec |
| Evening | Sunset at the Lindenhof |  | cities |  |
| Evening | Dinner in the Niederdorf |  | food |  |
| Evening | Christmas markets in the old town |  | cities | Nov, Dec |
| Night | Bars in Zurich West |  | cities |  |

## Sapporo (16)

| Slot | Idea | Note | Style | Months |
| --- | --- | --- | --- | --- |
| Early morning | Odori Park at sunrise |  | cities |  |
| Morning | Seafood breakfast at Nijo Market |  | food |  |
| Morning | Hokkaido Shrine in Maruyama Park |  | history |  |
| Morning | Day trip to Otaru's canal and glassworks |  | history |  |
| Late morning | Sapporo Beer Museum |  | food |  |
| Late morning | Historical Village of Hokkaido |  | history |  |
| Midday | Soup curry lunch |  | food |  |
| Afternoon | Moerenuma Park |  | nature |  |
| Afternoon | Shiroi Koibito Park |  | food |  |
| Afternoon | Sapporo TV Tower and an Odori Park walk |  | cities |  |
| Afternoon | Skiing at Niseko or Teine |  | snow | Jan, Feb, Mar, Dec |
| Afternoon | Sapporo Snow Festival |  | cities | Feb |
| Afternoon | Lavender fields in Furano |  | nature | Jul |
| Evening | Mount Moiwa ropeway at sunset |  | cities |  |
| Evening | Miso ramen in Ramen Alley |  | food |  |
| Night | Susukino's nightlife |  | cities |  |

## Lake Tahoe (15)

| Slot | Idea | Note | Style | Months |
| --- | --- | --- | --- | --- |
| Early morning | Sunrise at Emerald Bay |  | nature |  |
| Morning | Vikingsholm and the Emerald Bay trail |  | history |  |
| Morning | Heavenly Gondola |  | nature |  |
| Late morning | Sand Harbor's clear coves |  | beaches |  |
| Late morning | Kayak or paddleboard the lake |  | nature | Jun, Jul, Aug, Sep |
| Late morning | Skiing at Palisades or Heavenly |  | snow | Jan, Feb, Mar, Apr, Dec |
| Midday | Lunch in South Lake Tahoe |  | food |  |
| Afternoon | Bike the Tahoe East Shore Trail |  | nature |  |
| Afternoon | Tahoe City and the Truckee River |  | cities |  |
| Afternoon | Eagle Falls hike |  | nature |  |
| Afternoon | ⚑ Thunderbird Lodge tour |  | history | Jun, Jul, Aug, Sep |
| Evening | Sunset on the west shore |  | nature |  |
| Evening | Lakeside dinner |  | food |  |
| Evening | Après-ski in the village |  | snow | Jan, Feb, Mar, Dec |
| Night | Stargazing on the shore |  | nature |  |

## Mexico City (15)

| Slot | Idea | Note | Style | Months |
| --- | --- | --- | --- | --- |
| Early morning | Chapultepec Park at sunrise |  | nature |  |
| Morning | Day trip to Teotihuacan's pyramids |  | history |  |
| Morning | Templo Mayor and the Zócalo |  | history |  |
| Late morning | National Museum of Anthropology |  | history |  |
| Late morning | Frida Kahlo Museum in Coyoacán |  | cities |  |
| Midday | Tacos al pastor lunch |  | food |  |
| Afternoon | Palacio de Bellas Artes |  | cities |  |
| Afternoon | Xochimilco's trajineras |  | cities |  |
| Afternoon | Roma and Condesa's streets |  | cities |  |
| Afternoon | Jacarandas in bloom along Reforma |  | nature | Mar, Apr |
| Afternoon | Day of the Dead altars and parades |  | history | Oct, Nov |
| Evening | Sunset from the Torre Latinoamericana |  | cities |  |
| Evening | Dinner in Polanco |  | food |  |
| Night | Mariachis at Plaza Garibaldi |  | cities |  |
| Night | Lucha libre at Arena México |  | cities |  |

## Lima (12)

| Slot | Idea | Note | Style | Months |
| --- | --- | --- | --- | --- |
| Early morning | Malecón cliff walk in Miraflores |  | nature |  |
| Morning | Historic centre and the Plaza Mayor |  | history |  |
| Morning | Larco Museum |  | history |  |
| Late morning | Huaca Pucllana's adobe pyramid |  | history |  |
| Late morning | Barranco's murals and bridge |  | cities |  |
| Midday | Ceviche lunch at a cevichería |  | food |  |
| Afternoon | San Francisco Monastery's catacombs |  | history |  |
| Afternoon | Paragliding off the Miraflores cliffs |  | nature |  |
| Afternoon | Parque del Amor |  | cities |  |
| Evening | Sunset on the Malecón |  | nature |  |
| Evening | Nikkei dinner |  | food |  |
| Night | The Magic Water Circuit's fountains |  | cities |  |

## Bangkok (14)

| Slot | Idea | Note | Style | Months |
| --- | --- | --- | --- | --- |
| Early morning | Wat Arun at sunrise |  | history |  |
| Morning | Grand Palace and Wat Phra Kaew |  | history |  |
| Morning | Wat Pho's reclining Buddha |  | history |  |
| Morning | Day trip to Ayutthaya's temples |  | history |  |
| Late morning | Floating market at Damnoen Saduak |  | cities |  |
| Late morning | Jim Thompson House |  | history |  |
| Midday | Pad thai lunch |  | food |  |
| Afternoon | Chao Phraya river boat |  | cities |  |
| Afternoon | Chatuchak Weekend Market | Weekends | cities |  |
| Afternoon | Lumpini Park |  | nature |  |
| Evening | Rooftop bar at sunset |  | cities |  |
| Evening | Yaowarat's street food in Chinatown |  | food |  |
| Night | Muay Thai fight night |  | cities |  |
| Night | Loy Krathong lanterns on the river |  | cities | Nov |

## Kyoto & Osaka (14)

| Slot | Idea | Note | Style | Months |
| --- | --- | --- | --- | --- |
| Early morning | Fushimi Inari's torii gates at dawn |  | history |  |
| Morning | Kiyomizu-dera |  | history |  |
| Morning | Arashiyama's bamboo grove |  | nature |  |
| Late morning | Kinkaku-ji, the Golden Pavilion |  | history |  |
| Late morning | Nara's deer park and Todai-ji |  | history |  |
| Midday | Nishiki Market lunch |  | food |  |
| Midday | Hanami in Maruyama Park |  | nature | Mar, Apr |
| Afternoon | Gion's streets and tea houses |  | history |  |
| Afternoon | Osaka Castle |  | history |  |
| Afternoon | The Philosopher's Path |  | nature |  |
| Afternoon | Autumn leaves at Tofuku-ji |  | nature | Nov |
| Evening | Dotonbori's lights and street food |  | food |  |
| Evening | Kaiseki dinner in Kyoto |  | food |  |
| Night | Shinsekai and Tsutenkaku at night |  | cities |  |

## Hong Kong (13)

| Slot | Idea | Note | Style | Months |
| --- | --- | --- | --- | --- |
| Early morning | Victoria Peak at sunrise |  | cities |  |
| Morning | Dim sum breakfast |  | food |  |
| Morning | The Big Buddha and Ngong Ping |  | history |  |
| Late morning | Star Ferry across the harbour |  | cities |  |
| Late morning | Man Mo Temple |  | history |  |
| Midday | Roast goose lunch |  | food |  |
| Afternoon | Dragon's Back hike |  | nature |  |
| Afternoon | Stanley Market and beach |  | beaches |  |
| Afternoon | M+ museum in West Kowloon |  | cities |  |
| Evening | Symphony of Lights from Tsim Sha Tsui |  | cities |  |
| Evening | Dinner in Central |  | food |  |
| Night | Temple Street Night Market |  | food |  |
| Night | Lan Kwai Fong's bars |  | cities |  |

## New Orleans (14)

| Slot | Idea | Note | Style | Months |
| --- | --- | --- | --- | --- |
| Early morning | Café du Monde's beignets at dawn |  | food |  |
| Morning | French Quarter walk and Jackson Square |  | history |  |
| Morning | National WWII Museum |  | history |  |
| Late morning | Garden District mansions by streetcar |  | history |  |
| Late morning | Swamp tour |  | nature |  |
| Midday | Po'boy or gumbo lunch |  | food |  |
| Afternoon | St. Louis Cemetery No. 1 tour |  | history |  |
| Afternoon | Steamboat cruise on the Mississippi |  | cities |  |
| Afternoon | Mardi Gras World |  | cities |  |
| Afternoon | Mardi Gras parades |  | cities | Feb, Mar |
| Afternoon | Jazz Fest at the Fair Grounds |  | cities | Apr, May |
| Evening | Preservation Hall jazz |  | cities |  |
| Evening | Creole dinner in the Quarter |  | food |  |
| Night | Live music on Frenchmen Street |  | cities |  |

## Rome (12)

| Slot | Idea | Note | Style | Months |
| --- | --- | --- | --- | --- |
| Early morning | Trevi Fountain before the crowds |  | history |  |
| Morning | Colosseum and the Roman Forum |  | history |  |
| Morning | Vatican Museums and the Sistine Chapel | Book ahead | history |  |
| Late morning | St. Peter's Basilica |  | history |  |
| Late morning | The Pantheon |  | history |  |
| Midday | Carbonara lunch in Trastevere |  | food |  |
| Afternoon | Borghese Gallery and gardens |  | cities |  |
| Afternoon | Spanish Steps and Via Condotti |  | cities |  |
| Afternoon | Palatine Hill |  | history |  |
| Evening | Sunset from the Gianicolo |  | cities |  |
| Evening | Aperitivo in Campo de' Fiori |  | food |  |
| Night | Gelato in a lit-up Piazza Navona |  | cities |  |

## Athens (14)

| Slot | Idea | Note | Style | Months |
| --- | --- | --- | --- | --- |
| Early morning | The Acropolis at opening |  | history |  |
| Morning | Acropolis Museum |  | history |  |
| Morning | Ancient Agora and the Temple of Hephaestus |  | history |  |
| Late morning | Plaka's old streets |  | history |  |
| Late morning | National Archaeological Museum |  | history |  |
| Midday | Souvlaki lunch in Monastiraki |  | food |  |
| Afternoon | Panathenaic Stadium |  | history |  |
| Afternoon | National Garden and the guard change at Syntagma |  | cities |  |
| Afternoon | Anafiotika's island-style lanes |  | cities |  |
| Afternoon | Beach afternoon on the Athens Riviera |  | beaches | Jun, Jul, Aug, Sep |
| Evening | Cape Sounion's Temple of Poseidon at sunset |  | history |  |
| Evening | Sunset from Lycabettus Hill |  | cities |  |
| Evening | Taverna dinner in Psyrri |  | food |  |
| Night | Rooftop bar facing the Acropolis |  | cities |  |

## Cairo (12)

| Slot | Idea | Note | Style | Months |
| --- | --- | --- | --- | --- |
| Early morning | Pyramids of Giza at opening |  | history |  |
| Morning | The Grand Egyptian Museum |  | history |  |
| Morning | Saqqara and the Step Pyramid |  | history |  |
| Late morning | The Egyptian Museum in Tahrir Square |  | history |  |
| Late morning | Islamic Cairo and Al-Azhar Mosque |  | history |  |
| Midday | Koshari lunch |  | food |  |
| Afternoon | Khan el-Khalili bazaar |  | cities |  |
| Afternoon | Citadel of Saladin |  | history |  |
| Afternoon | Coptic Cairo's churches |  | history |  |
| Evening | Felucca sail on the Nile at sunset |  | cities |  |
| Evening | Sound and light show at the pyramids |  | history |  |
| Night | Dinner cruise on the Nile |  | food |  |

## Prague (13)

| Slot | Idea | Note | Style | Months |
| --- | --- | --- | --- | --- |
| Early morning | Charles Bridge at dawn |  | history |  |
| Morning | Prague Castle and St. Vitus Cathedral |  | history |  |
| Morning | Old Town Square and the Astronomical Clock |  | history |  |
| Late morning | The Jewish Quarter's synagogues |  | history |  |
| Late morning | Petřín Hill and its lookout tower |  | nature |  |
| Midday | Svíčková lunch in a pub |  | food |  |
| Afternoon | Vyšehrad fortress |  | history |  |
| Afternoon | Wenceslas Square |  | history |  |
| Afternoon | Letná Park's beer garden |  | food |  |
| Afternoon | Christmas markets in the Old Town |  | cities | Nov, Dec |
| Evening | Vltava river cruise at sunset |  | cities |  |
| Evening | Czech beer hall dinner |  | food |  |
| Night | Classical concert in a church |  | cities |  |

## Vienna (14)

| Slot | Idea | Note | Style | Months |
| --- | --- | --- | --- | --- |
| Early morning | Schönbrunn's gardens at opening |  | history |  |
| Morning | Schönbrunn Palace |  | history |  |
| Morning | St. Stephen's Cathedral |  | history |  |
| Late morning | The Hofburg and the Sisi Museum |  | history |  |
| Late morning | Kunsthistorisches Museum |  | cities |  |
| Midday | Wiener schnitzel lunch |  | food |  |
| Afternoon | Coffee and cake at a classic café |  | food |  |
| Afternoon | The Belvedere and Klimt's The Kiss |  | cities |  |
| Afternoon | Naschmarkt |  | food |  |
| Afternoon | The Prater and its giant Ferris wheel |  | cities |  |
| Evening | Opera, or a concert at the Musikverein |  | cities |  |
| Evening | Heuriger wine tavern dinner |  | food |  |
| Night | Christmas markets at the Rathaus |  | cities | Nov, Dec |
| Night | Bars along the Danube Canal |  | cities |  |

## Marrakech (13)

| Slot | Idea | Note | Style | Months |
| --- | --- | --- | --- | --- |
| Early morning | Jardin Majorelle at opening |  | nature |  |
| Morning | The medina's souks |  | cities |  |
| Morning | Bahia Palace |  | history |  |
| Morning | Day trip to the Atlas Mountains |  | nature |  |
| Late morning | Ben Youssef Madrasa |  | history |  |
| Late morning | Saadian Tombs |  | history |  |
| Midday | Tagine lunch |  | food |  |
| Afternoon | Hammam afternoon |  | cities |  |
| Afternoon | Koutoubia Mosque's gardens |  | history |  |
| Afternoon | Le Jardin Secret |  | nature |  |
| Evening | Jemaa el-Fna at dusk |  | cities |  |
| Evening | Rooftop dinner over the medina |  | food |  |
| Night | Dinner under the stars in the Agafay desert |  | nature |  |

## New York (14)

| Slot | Idea | Note | Style | Months |
| --- | --- | --- | --- | --- |
| Early morning | Brooklyn Bridge at sunrise |  | cities |  |
| Morning | Statue of Liberty and Ellis Island |  | history |  |
| Morning | Central Park walk |  | nature |  |
| Late morning | The Met |  | cities |  |
| Late morning | 9/11 Memorial and Museum |  | history |  |
| Midday | Bagel or pizza lunch |  | food |  |
| Afternoon | The High Line and Chelsea Market |  | cities |  |
| Afternoon | MoMA |  | cities |  |
| Afternoon | Top of the Rock or the Empire State Building |  | cities |  |
| Evening | Sunset from DUMBO |  | cities |  |
| Evening | A Broadway show |  | cities |  |
| Evening | Rockefeller Center's tree and rink |  | cities | Dec |
| Night | Times Square at night |  | cities |  |
| Night | Jazz in Greenwich Village |  | cities |  |

## San Francisco (14)

| Slot | Idea | Note | Style | Months |
| --- | --- | --- | --- | --- |
| Early morning | Golden Gate Bridge at sunrise from Battery Spencer |  | cities |  |
| Morning | The Ferry Building's market |  | food |  |
| Morning | Alcatraz | Book ahead | history |  |
| Morning | Muir Woods' redwoods |  | nature |  |
| Late morning | Cable car to Fisherman's Wharf |  | cities |  |
| Late morning | Golden Gate Park and its gardens |  | nature |  |
| Midday | Mission burrito lunch |  | food |  |
| Afternoon | Bike across the Golden Gate to Sausalito |  | cities |  |
| Afternoon | Chinatown and North Beach |  | cities |  |
| Afternoon | Lands End trail |  | nature |  |
| Afternoon | Exploratorium on the Embarcadero |  | cities |  |
| Evening | Sunset from Twin Peaks |  | cities |  |
| Evening | Dinner in North Beach |  | food |  |
| Night | Night view from Alamo Square |  | cities |  |

## Toronto (14)

| Slot | Idea | Note | Style | Months |
| --- | --- | --- | --- | --- |
| Early morning | Sunrise ferry to the Toronto Islands |  | nature |  |
| Morning | St. Lawrence Market breakfast |  | food |  |
| Morning | Royal Ontario Museum |  | history |  |
| Morning | Day trip to Niagara Falls |  | nature |  |
| Late morning | Art Gallery of Ontario |  | cities |  |
| Late morning | Kensington Market |  | cities |  |
| Midday | Peameal bacon sandwich lunch |  | food |  |
| Afternoon | CN Tower's EdgeWalk or deck |  | cities |  |
| Afternoon | Distillery District |  | history |  |
| Afternoon | Harbourfront walk |  | cities |  |
| Afternoon | Casa Loma |  | history |  |
| Evening | Sunset from the Toronto Islands |  | nature |  |
| Evening | Dinner in Chinatown or Little Italy |  | food |  |
| Night | A Raptors or Leafs game |  | cities |  |

## Buenos Aires (13)

| Slot | Idea | Note | Style | Months |
| --- | --- | --- | --- | --- |
| Early morning | Puerto Madero at sunrise |  | cities |  |
| Morning | Recoleta Cemetery |  | history |  |
| Morning | Plaza de Mayo and the Casa Rosada |  | history |  |
| Late morning | Teatro Colón tour |  | history |  |
| Late morning | El Ateneo, a bookshop in an old theatre |  | cities |  |
| Midday | Empanadas lunch |  | food |  |
| Afternoon | La Boca's Caminito |  | cities |  |
| Afternoon | San Telmo's Sunday fair | Sundays | cities |  |
| Afternoon | Palermo's parks and rose garden |  | nature |  |
| Afternoon | MALBA museum |  | cities |  |
| Evening | A tango show |  | cities |  |
| Evening | Steak dinner at a parrilla |  | food |  |
| Night | Late-night bars in Palermo Soho |  | cities |  |
