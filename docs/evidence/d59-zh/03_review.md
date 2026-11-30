# World Hop in Simplified Chinese: the review (D59)

Drafted for the human's review. A translator's doubt is marked ⚑ and listed first in each section.

## Strings (586, 13 flagged)

| Key | English | Chinese |
| --- | --- | --- |
| `string\|level_2` | Area | ⚑ zoom levels 全球/区域/局部/近景 read as a progression; 地区 for Area would read like 区域<br>局部 |
| `string\|provider_kayak` | Kayak | ⚑ KAYAK's Chinese name (zh Wikipedia's title); its Chinese site writes KAYAK in Latin, which the check refuses here<br>客涯 |
| `string\|credit_imagery` | Earth imagery: NASA Earth Observatory — Blue Marble: Next Generation. Relief and ocean depths: GEBCO, by the British Oceanographic Data Centre | ⚑ Blue Marble kept, Next Generation as 新一代 (the check refuses Latin words outside its list); BODC as 英国海洋学数据中心<br>地球影像：NASA 地球观测站——Blue Marble：新一代。地形起伏与海洋深度：GEBCO，由英国海洋学数据中心提供 |
| `string\|about_trademarks` | Google Flights, Kayak and Skyscanner are trademarks of their owners. World Hop isn't affiliated with them. | ⚑ the brands' Chinese names (客涯 KAYAK, 天巡 Skyscanner): the check refuses Kayak and Skyscanner in Latin<br>Google 航班、客涯和天巡是其各自所有者的商标。World Hop 与它们没有关联。 |
| `string\|guide_temp` | %1$d° %2$s | ⚑ no space before the unit: Chinese writes 14°C (guide_temp_range likewise)<br>%1$d°%2$s |
| `plural\|stops_in` | %1$d stops in %2$s | ⚑ 经停 for a stop, as Google Flights says; batch 1's fare_stops and fare_nonstop should match. Chinese OTAs say 中转 for a change of plane<br>经停 %1$d 次（%2$s） |
| `string\|filter_tours` | Tours | ⚑ Tours = tour agencies, tour operators and excursions; 当地游 (local tours, as Chinese travel apps say). Alternatives: 导览, 旅游团<br>当地游 |
| `string\|plan_title` | Your plan | ⚑ 你的行程安排 (your itinerary), not 你的计划, so the day plan isn't confused with a saved plan (保存计划, 已保存为计划)<br>你的行程安排 |
| `string\|plan_arrival_detail` | %1$s from %2$s · stays put | ⚑ added a · between the airline and 从…起飞 (Volaris · 从蒂华纳起飞 · 位置固定), since the airline name may be Latin or Chinese<br>%1$s · 从%2$s起飞 · 位置固定 |
| `string\|tour_search_body` | Pinch Search to find flights to %1$s. | ⚑ UI names are quoted throughout this batch: 捏合“搜索”, “规划行程”, “行程”, “出发地”<br>捏合“搜索”，查找飞往%1$s的航班。 |
| `string\|finder_who_couple` | A couple | ⚑ 两人世界 (time for two) rather than 情侣, which leaves out married couples<br>两人世界 |
| `string\|finder_picks_peak` | %1$s's %2$s peak in %3$s %4$s, right when you can go. | ⚑ reordered %4$s%3$s: the full month name is 三月, so it reads 三月下旬; 进入最佳时节 fits every peak (blossoms, whales, markets)<br>%1$s的%2$s%4$s%3$s进入最佳时节，正好赶上你能去的时候。 |
| `string\|finder_set_up` | Set up %1$s | ⚑ 安排 = set up the trip on these dates; finder_ready_title follows (行程安排好啦)<br>安排 %1$s |
| `string\|list_separator` | ,  | 、 |
| `string\|dot_separator` |  ·  |  ·  |
| `string\|tagline` | Spin the globe. Pick your flight. | 转动地球，挑选你的航班。 |
| `string\|round_trip` | Round trip | 往返 |
| `string\|one_way` | One way | 单程 |
| `plural\|passengers_n` | %1$d passengers | %1$d 位乘客 |
| `string\|swap` | Swap airports | 互换机场 |
| `string\|departure` | Departure | 去程 |
| `string\|return_label` | Return | 返程 |
| `string\|recent` | Recent searches | 最近搜索 |
| `string\|settings` | Settings | 设置 |
| `string\|level_0` | Globe | 全球 |
| `string\|level_1` | Region | 区域 |
| `string\|level_3` | Close-up | 近景 |
| `string\|zoom_in` | Zoom in | 放大 |
| `string\|zoom_out` | Zoom out | 缩小 |
| `string\|from` | From | 出发地 |
| `string\|to` | To | 目的地 |
| `string\|reset_view` | Reset view | 重置视角 |
| `string\|loading_airports` | Loading airports… | 正在加载机场… |
| `string\|data_failed` | Airport data couldn't be loaded. Reinstall World Hop. | 无法加载机场数据。请重新安装 World Hop。 |
| `string\|no_matches` | No airports match "%1$s". Try a city, airport name or 3-letter code. | 没有与“%1$s”匹配的机场。试试输入城市、机场名称或 3 位字母代码。 |
| `string\|suggestion_headline` | %1$s · %2$s | %1$s · %2$s |
| `string\|suggestion_supporting` | %1$s, %2$s | %1$s，%2$s |
| `string\|clear_field` | Clear | 清除 |
| `string\|select_dates` | Select dates | 选择日期 |
| `string\|dates_range` | %1$s – %2$s | %1$s – %2$s |
| `string\|status_no_from` | Pick your departure airport on the globe, or type a city or code. | 在地球上选择出发机场，也可以输入城市名或机场代码。 |
| `string\|status_no_to` | Now pick where you're going. | 现在选择你要去的地方。 |
| `string\|status_same_airport` | From and To are the same airport. Pick a different one. | 出发地和目的地是同一个机场，请另选一个。 |
| `string\|status_no_departure` | Choose your dates. | 选择出行日期。 |
| `string\|status_departure_past` | That departure date has passed. Choose new dates. | 出发日期已过，请重新选择日期。 |
| `string\|status_too_far_ahead` | Dates must be within 330 days. | 日期必须在 330 天以内。 |
| `string\|status_no_return` | Choose a return date, or switch to One way. | 选择返程日期，或改为单程。 |
| `string\|status_return_before_departure` | Return must be on or after departure. | 返程日期不能早于出发日期。 |
| `string\|status_ready` | Ready. Search opens %1$s in your browser. | 准备就绪。“搜索”会在浏览器中打开 %1$s。 |
| `string\|provider_google` | Google Flights | Google 航班 |
| `string\|browser_failed_title` | Couldn't open your browser | 无法打开浏览器 |
| `string\|browser_failed_body` | Copy the link and open it in PICO Browser. | 复制链接，然后在 PICO 浏览器中打开。 |
| `string\|copy_link` | Copy link | 复制链接 |
| `string\|close` | Close | 关闭 |
| `string\|link_copied` | Link copied | 链接已复制 |
| `string\|which_airport` | Which airport? | 哪个机场？ |
| `string\|cancel` | Cancel | 取消 |
| `string\|zoom_in_here` | Zoom in here | 放大这里 |
| `string\|no_airports_here` | No airports here. Zoom out or type a city. | 这里没有机场。试试缩小，或输入城市名。 |
| `string\|label_from` | FROM · %1$s | 出发地 · %1$s |
| `string\|label_to` | TO · %1$s | 目的地 · %1$s |
| `string\|ring_label` | %1$s · %2$s | %1$s · %2$s |
| `plural\|ring_label_airports` | %1$s · %2$d airports | %1$s · %2$d 个机场 |
| `string\|dates_passed` | Those dates have passed. Choose new dates. | 这些日期已过，请重新选择日期。 |
| `string\|recent_title` | %1$s → %2$s | %1$s → %2$s |
| `string\|recent_subtitle` | %1$s · %2$s | %1$s · %2$s |
| `string\|dock_city_hint` | City or code | 城市或代码 |
| `string\|dock_search` | Search | 搜索 |
| `string\|dock_save_plan` | Save plan | 保存计划 |
| `string\|dock_add_dates` | Add dates | 添加日期 |
| `string\|dock_dates_caption` | %1$s · %2$s | %1$s · %2$s |
| `string\|adults` | Adults | 成人 |
| `plural\|adults_n` | %1$d adults | %1$d 位成人 |
| `string\|done` | Done | 完成 |
| `string\|recent_searches` | Recent searches | 最近搜索 |
| `string\|recents_globe_hint` | Or pinch an airport on the globe | 或在地球上捏合一个机场 |
| `string\|active_field` | Pinching the globe fills this field | 在地球上捏合即可填入此栏 |
| `string\|settings_provider` | Search flights with | 搜索航班时使用 |
| `string\|provider_skyscanner` | Skyscanner | 天巡 |
| `string\|settings_globe` | Globe | 地球 |
| `string\|auto_rotate` | Auto-rotate | 自动旋转 |
| `string\|reduce_motion` | Reduce motion | 减弱动态效果 |
| `string\|settings_trips` | Trips | 行程 |
| `string\|landmarks_in_room` | Landmarks in your room | 房间里的地标 |
| `string\|settings_chupi` | Chupi | Chupi |
| `string\|settings_language` | Language | 语言 |
| `string\|language_row` | App language | 应用语言 |
| `string\|language_system` | System | 跟随系统 |
| `string\|language_footnote` | System follows your headset's language. A change restarts World Hop; your trips and plans stay. | “跟随系统”会使用头显的语言。更改语言后，World Hop 会重新启动，你的行程和计划都会保留。 |
| `string\|language_confirm_title` | Restart in %1$s? | 以 %1$s 重新启动？ |
| `string\|language_confirm_system` | Restart in your headset's language? | 以头显的语言重新启动？ |
| `string\|language_confirm_body` | World Hop closes and opens again in the language you picked. Your trips, plans and recent searches stay. | World Hop 会关闭，并以你选择的语言重新打开。你的行程、计划和最近搜索都会保留。 |
| `string\|language_restart` | Restart | 重新启动 |
| `string\|settings_live` | Live services | 在线服务 |
| `string\|live_switch` | Live services | 在线服务 |
| `string\|live_switch_detail` | Live flight prices, travel guides, places and Plan my trip with AI. Uses the internet and your own API keys. | 实时机票价格、旅行指南、地点推荐，以及用 AI 规划行程。需要联网和你自己的 API 密钥。 |
| `string\|live_switch_needs_keys` | Add your SerpApi and Anthropic keys below to turn this on. | 在下方添加你的 SerpApi 和 Anthropic 密钥后即可开启。 |
| `string\|live_footnote` | Off: World Hop works offline. Chupi's guide, saved plans and day plans stay on this headset, and Book opens Google Flights in your browser. | 关闭时：World Hop 离线运行。Chupi 的指南、保存的计划和每日安排都留在这台头显上，“预订”会在浏览器中打开 Google 航班。 |
| `string\|settings_keys` | Your API keys | 你的 API 密钥 |
| `string\|keys_footnote` | Live services use your own keys. They stay on this headset, encrypted, and each goes only to its own service. Searches and plans count against your accounts. | 在线服务使用你自己的密钥。密钥加密保存在这台头显上，且每个密钥只会发送给它自己的服务。搜索和规划会计入你的账户用量。 |
| `string\|key_serpapi_detail` | Flight prices and Things to do | 机票价格和游玩推荐 |
| `string\|key_anthropic_detail` | Plan my trip with AI (Claude) | 用 AI 规划行程（Claude） |
| `string\|key_not_added` | Not added | 未添加 |
| `string\|key_works` | Works | 可用 |
| `plural\|key_searches_left` | Works · %d searches left | 可用 · 剩余 %d 次搜索 |
| `string\|key_no_searches` | No searches left this month | 本月搜索次数已用完 |
| `string\|key_rejected` | Not accepted | 未被接受 |
| `string\|key_refused_access` | Access refused | 访问被拒绝 |
| `string\|key_unchecked` | Not checked yet | 尚未验证 |
| `string\|key_check_failed` | Couldn't check | 无法验证 |
| `string\|key_unreadable` | Enter it again | 请重新输入 |
| `string\|key_sheet_title` | %1$s key | %1$s 密钥 |
| `string\|key_sheet_serpapi_note` | Flight prices and Things to do use your SerpApi key. Its free plan has 250 searches a month: each flight search and each new list of places uses one. | 机票价格和游玩推荐使用你的 SerpApi 密钥。它的免费套餐每月有 250 次搜索：每次航班搜索和每个新的地点列表各用一次。 |
| `string\|key_sheet_anthropic_note` | Plan my trip uses your Anthropic key: each plan is one request to Claude on your account. | 规划行程使用你的 Anthropic 密钥：每次规划都会用你的账户向 Claude 发送一次请求。 |
| `string\|key_field` | Paste or type your key | 粘贴或输入你的密钥 |
| `string\|key_show` | Show | 显示 |
| `string\|key_hide` | Hide | 隐藏 |
| `string\|key_paste` | Paste | 粘贴 |
| `string\|key_get` | Get a key | 获取密钥 |
| `string\|key_save` | Save | 保存 |
| `string\|key_checking` | Checking… | 正在验证… |
| `string\|key_remove` | Remove key | 移除密钥 |
| `string\|key_remove_armed` | Tap again to remove | 再点一次即可移除 |
| `string\|key_sheet_offline` | Live services is off, so World Hop checks the key when you turn it on. | “在线服务”已关闭，开启后 World Hop 会验证这个密钥。 |
| `string\|key_warn_prefix` | Anthropic keys usually start with sk-ant-. | Anthropic 密钥通常以 sk-ant- 开头。 |
| `string\|key_msg_empty` | Paste or type a key first. | 请先粘贴或输入密钥。 |
| `string\|key_msg_chars` | A key has no spaces or line breaks. Check what you pasted. | 密钥里不能有空格或换行。请检查粘贴的内容。 |
| `string\|key_msg_short` | That's too short to be a key. | 这太短了，不像是密钥。 |
| `string\|key_msg_long` | That's too long to be a key. | 这太长了，不像是密钥。 |
| `string\|key_msg_rejected` | %1$s didn't accept this key. Check it and try again. | %1$s 未接受这个密钥。请检查后重试。 |
| `string\|key_msg_failed` | World Hop couldn't store the key on this headset. Try again. | World Hop 无法在这台头显上保存密钥。请重试。 |
| `string\|key_msg_nothing_to_paste` | There's nothing to paste. | 没有可粘贴的内容。 |
| `string\|chupi_switch` | Chupi | Chupi |
| `string\|chupi_switch_detail` | A hummingbird who helps you explore | 陪你一起探索的蜂鸟 |
| `string\|chupi_sounds` | Chupi's sounds | Chupi 的声音 |
| `string\|chupi_sounds_detail` | Chirps and wing sounds | 啾啾声和振翅声 |
| `string\|chupi_button` | Talk to Chupi | 和 Chupi 聊聊 |
| `string\|chupi_tip_title` | Oops, seems like Chupi went for a walk! | 哎呀，Chupi 好像出去溜达了！ |
| `string\|chupi_tip_body` | Press %1$s to summon it back. | 按“%1$s”，就能把它叫回来。 |
| `string\|chupi_chat_title` | Chupi | Chupi |
| `string\|chupi_chat_greeting` | Hi, I'm Chupi! Want help picking a trip? Tell me where you fly from, what you love on a trip and when you could go. | 嗨，我是 Chupi！想让我帮你挑一趟旅行吗？告诉我你从哪里出发、旅行时最喜欢什么，还有你什么时候能去。 |
| `string\|chupi_chat_hint` | Ask Chupi… | 问问 Chupi… |
| `string\|chupi_chat_send` | Send | 发送 |
| `string\|chupi_chat_close` | Close | 关闭 |
| `string\|chupi_chat_thinking` | Chupi is thinking | Chupi 正在思考 |
| `plural\|chupi_quota_left` | %1$d of %2$d questions left | 还剩 %1$d 个问题（共 %2$d 个） |
| `plural\|chupi_quota_opens_soon` | Questions to Chupi open soon: %1$d every 24 hours. | 即将开放向 Chupi 提问：每 24 小时可问 %1$d 个问题。 |
| `plural\|chupi_quota_used_up` | That's your %1$d questions for now. The next one frees up in %2$s. | 你的 %1$d 个问题暂时用完了。%2$s后可以再问下一个。 |
| `string\|chupi_quota_checking` | Checking your questions… | 正在查看你的提问次数… |
| `string\|chupi_quota_offline` | Chupi needs the internet to chat. Check your connection, then try again. | Chupi 需要联网才能聊天。请检查网络连接，然后重试。 |
| `string\|chupi_quota_trouble` | Chupi couldn't check your questions. Try again in a moment. | Chupi 没能查到你的提问次数。请稍后再试。 |
| `string\|chupi_quota_paused` | Chupi is resting for a while. Try again later. | Chupi 要休息一会儿。请稍后再试。 |
| `string\|chupi_quota_retry` | Try again | 重试 |
| `string\|chupi_quota_wait_hours_minutes` | %1$d h %2$d min | %1$d 小时 %2$d 分钟 |
| `string\|chupi_quota_wait_hours` | %1$d h | %1$d 小时 |
| `string\|chupi_quota_wait_minutes` | %1$d min | %1$d 分钟 |
| `string\|chupi_trouble_offline` | I can't reach the internet right now. Try again in a moment? | 我现在连不上网。过一会儿再试试？ |
| `string\|chupi_trouble_busy` | I'm a bit busy. Give me a few seconds and ask again. | 我有点忙。等几秒钟再问我吧。 |
| `string\|chupi_trouble_tangled` | My thoughts got tangled. Could you ask me again? | 我的思绪乱成一团了。能再问我一次吗？ |
| `string\|chupi_trouble_declined` | I can't help with that one, but I'd love to help you find a trip. | 这个我帮不上忙，不过我很乐意帮你找一趟旅行。 |
| `string\|chupi_trouble_too_long` | That got long! Could you ask a smaller question? | 说得太长啦！能问个小一点的问题吗？ |
| `string\|chupi_privacy` | Chupi works right on this headset, even offline: its questions, your answers and its picks never leave it. | Chupi 直接在这台头显上运行，离线也能用：它的问题、你的回答和它的推荐都不会离开这台头显。 |
| `string\|label_size` | Label size | 标签大小 |
| `string\|settings_distance` | Distance | 距离 |
| `string\|clear_recents` | Clear recent searches | 清除最近搜索 |
| `string\|tap_again_clear` | Tap again to clear | 再点一次即可清除 |
| `string\|about` | About | 关于 |
| `string\|credit_airports` | Airport data: OurAirports (public domain), snapshot %1$s | 机场数据：OurAirports（公有领域），快照日期 %1$s |
| `string\|credit_airport_names` | Airport names in Chinese: Wikidata (CC0) and Chinese Wikipedia | 机场中文名称：Wikidata（CC0）与中文维基百科 |
| `string\|about_privacy` | World Hop works offline unless Live services is on. With it on, when you search, World Hop sends your trip's airports, dates and passengers to SerpApi to fetch fares from Google Flights, and loads airline logos from Google's servers. For a saved trip, it asks SerpApi for places near the destination airport and Wikivoyage for a guide to the city, and loads their photos. Plan my trip sends the trip's destination, dates, flight times and those places to Anthropic's Claude to write the plan. SerpApi and Anthropic are reached with the API keys you enter in Settings: World Hop keeps them encrypted on this headset and sends each only to its own service. Chupi's trip finder works on this headset and sends nothing. All of it is kept on this device. Flights, booking and places open on third-party websites, and World Hop doesn't see or store anything you do there. | 除非开启“在线服务”，World Hop 都会离线运行。开启后，当你搜索时，World Hop 会把行程的机场、日期和乘客人数发送给 SerpApi，以获取 Google 航班的票价，并从 Google 的服务器加载航空公司标志。对于已保存的行程，它会向 SerpApi 查询目的地机场附近的地点，向维基导游获取该城市的旅行指南，并加载相关照片。“规划行程”会把行程的目的地、日期、航班时间和这些地点发送给 Anthropic 的 Claude 来撰写计划。访问 SerpApi 和 Anthropic 时使用你在设置中输入的 API 密钥：World Hop 会把它们加密保存在这台头显上，且每个密钥只发送给它自己的服务。Chupi 的旅行推荐在这台头显上运行，不会发送任何内容。这些内容都只保存在这台设备上。航班、预订和地点会在第三方网站上打开，World Hop 看不到也不会存储你在那里的任何操作。 |
| `string\|units` | Units | 单位 |
| `string\|units_km` | km | 公里 |
| `string\|units_mi` | mi | 英里 |
| `string\|label_scale_percent` | %1$d%% | %1$d%% |
| `string\|about_version` | · Version %1$s | · 版本 %1$s |
| `string\|route_label` | %1$s → %2$s · %3$s | %1$s → %2$s · %3$s |
| `string\|km` | %1$s km | %1$s 公里 |
| `string\|mi` | %1$s mi | %1$s 英里 |
| `string\|status_ready_fares` | Ready. Search shows fares from Google Flights. | 准备就绪。“搜索”会显示来自 Google 航班的票价。 |
| `string\|status_ready_offline` | Ready. Save plan keeps this trip in Trips. | 准备就绪。“保存计划”会把这次旅行存到“行程”中。 |
| `string\|status_finding` | Finding fares… | 正在查找票价… |
| `string\|status_fares` | From %1$s. Choose a flight to open it. | %1$s 起。选一个航班即可打开。 |
| `string\|status_fares_level` | From %1$s, %2$s. Choose a flight to open it. | %1$s 起，%2$s。选一个航班即可打开。 |
| `string\|status_fares_none` | No fares found for this trip. | 没有找到这趟行程的票价。 |
| `string\|status_fares_failed` | Couldn't load fares. Try Search again. | 无法加载票价。请再试一次“搜索”。 |
| `string\|fare_level_low` | a low price | 价格偏低 |
| `string\|fare_level_typical` | a typical price | 价格正常 |
| `string\|fare_level_high` | a high price | 价格偏高 |
| `string\|fares_caption` | %1$s → %2$s · %3$s | %1$s → %2$s · %3$s |
| `string\|fares_round_trip` | Round-trip prices | 往返价格 |
| `string\|fares_one_way` | One-way prices | 单程价格 |
| `string\|fares_from` | From %1$s | %1$s 起 |
| `string\|fares_from_level` | From %1$s, %2$s | %1$s 起，%2$s |
| `string\|fares_finding` | Finding fares… | 正在查找票价… |
| `string\|fares_none` | No fares found | 未找到票价 |
| `string\|fares_none_detail` | Google Flights has no fares for this trip right now. | Google 航班目前没有这趟行程的票价。 |
| `string\|fares_failed` | Couldn't load fares | 无法加载票价 |
| `string\|fares_failed_key` | SerpApi didn't accept your key. Check it in Settings. | SerpApi 未接受你的密钥。请在设置中检查。 |
| `string\|fares_failed_limit` | Your SerpApi account has no searches left for now. | 你的 SerpApi 账户暂时没有可用的搜索次数了。 |
| `string\|fares_failed_network` | Couldn't reach the fares service. Check the connection. | 无法连接票价服务。请检查网络连接。 |
| `string\|fares_failed_service` | The fares service didn't answer as expected. | 票价服务未按预期响应。 |
| `string\|fares_open_provider` | Open %1$s | 打开 %1$s |
| `string\|fares_idle` | Search flights to see fares here. | 搜索航班后，票价会显示在这里。 |
| `string\|fare_open` | Open this flight | 打开这个航班 |
| `string\|fare_nonstop` | Nonstop | 直飞 |
| `plural\|fare_stops` | %1$d stops | 经停 %1$d 次 |
| `string\|fare_row_headline` | %1$s · %2$s | %1$s · %2$s |
| `string\|fare_row_supporting` | %1$s · %2$s | %1$s · %2$s |
| `string\|fare_times` | %1$s – %2$s | %1$s – %2$s |
| `string\|fare_times_next_day` | %1$s – %2$s +%3$d | %1$s – %2$s +%3$d |
| `string\|fare_duration_hm` | %1$d h %2$d m | %1$d 小时 %2$d 分 |
| `string\|fare_duration_m` | %1$d m | %1$d 分钟 |
| `string\|route_price` | from %1$s | %1$s 起 |
| `string\|credit_fares` | Fares: Google Flights, through SerpApi. Airline logos: Google | 票价：Google 航班，经由 SerpApi 提供。航空公司标志：Google |
| `string\|trips` | Trips | 行程 |
| `string\|trips_cd` | Saved trips, %1$d | 已保存 %1$d 个行程 |
| `string\|save_trip` | Save trip | 保存行程 |
| `string\|saved_open` | Saved. Open in Trips | 已保存。在“行程”中打开 |
| `plural\|trips_full` | You have %1$d saved trips. Delete one to save another. | 你已保存 %1$d 个行程。删除一个后才能再保存。 |
| `plural\|trips_count` | %1$d saved | 已保存 %1$d 个 |
| `string\|trips_empty` | No saved trips yet | 还没有保存的行程 |
| `string\|trips_empty_detail` | Save a flight from the fares window to see it here. | 在票价窗口中保存航班，它就会显示在这里。 |
| `string\|trip_new` | New | 新 |
| `string\|trip_already` | Already in your trips | 已在你的行程中 |
| `string\|undo` | Undo | 撤销 |
| `string\|trip_deleted` | Trip deleted | 行程已删除 |
| `string\|plan_saved` | Plan saved to your trips | 计划已保存到你的行程 |
| `string\|trip_plan_chip` | Plan | 计划 |
| `string\|trip_price_plan` | Saved as a plan | 已保存为计划 |
| `string\|plan_flights` | Flights | 航班 |
| `string\|plan_flights_not_picked` | Not picked yet | 尚未选择 |
| `string\|plan_leg_going` | Going · %1$s · %2$s → %3$s | 去程 · %1$s · %2$s → %3$s |
| `string\|plan_leg_back` | Coming back · %1$s · %2$s → %3$s | 返程 · %1$s · %2$s → %3$s |
| `string\|plan_leg_detail` | %1$s to %2$s · any flight that day | %1$s飞往%2$s · 当天任意航班 |
| `string\|plan_book` | Book on Google Flights | 在 Google 航班预订 |
| `string\|plan_book_note` | Opens Google Flights with these dates in the browser. You pick the flights and pay there. | 在浏览器中打开已填好这些日期的 Google 航班。你在那里选择航班并付款。 |
| `string\|guide_credit` | From Chupi's built-in guide · works offline | 来自 Chupi 的内置指南 · 离线可用 |
| `string\|guide_weather` | Weather, %1$s | 天气（%1$s） |
| `string\|guide_highs` | Highs of %1$s | 最高气温 %1$s |
| `string\|guide_temp_range` | %1$d–%2$d° %3$s | %1$d–%2$d°%3$s |
| `string\|guide_free_day` | Free day to explore %1$s | 自由活动，随意探索%1$s |
| `string\|guide_check_in` | Check in and settle | 办理入住，安顿下来 |
| `string\|guide_check_out` | Check out | 办理退房 |
| `string\|guide_check_out_note` | Ask to store your bags | 可以问问能否寄存行李 |
| `string\|guide_breakfast_anywhere` | A café near where you stay | 住处附近的咖啡馆 |
| `string\|guide_lunch_in` | A bite in %1$s | 在%1$s简单吃点 |
| `string\|guide_lunch_anywhere` | A bite nearby | 在附近简单吃点 |
| `string\|guide_dinner_in` | A table in %1$s | 在%1$s找家餐厅 |
| `string\|guide_unit_c` | C | C |
| `string\|guide_unit_f` | F | F |
| `string\|guide_peak` | %1$s peak %2$s | %1$s最佳时期 %2$s |
| `string\|plan_no_guide` | Chupi's guide doesn't cover this place yet. Turn on Live services in Settings to plan it with AI. | Chupi 的指南还没有收录这个地方。前往设置打开“在线服务”，即可用 AI 规划。 |
| `string\|plan_no_guide_key` | Chupi's guide doesn't cover this place yet. Add your Anthropic key in Settings to plan it with AI. | Chupi 的指南还没有收录这个地方。在设置中添加你的 Anthropic 密钥，即可用 AI 规划。 |
| `string\|plan_add_ideas` | Chupi's ideas | Chupi 的点子 |
| `string\|plan_add_no_ideas` | Chupi's guide has no ideas for this place yet. | Chupi 的指南里还没有这个地方的点子。 |
| `string\|trip_title` | %1$s → %2$s | %1$s → %2$s |
| `string\|trip_dates_round` | %1$s – %2$s | %1$s – %2$s |
| `string\|trip_dates_oneway` | %1$s · One way | %1$s · 单程 |
| `string\|trip_subtitle_round` | %1$s – %2$s · %3$s · %4$s · %5$s | %1$s – %2$s · %3$s · %4$s · %5$s |
| `string\|trip_subtitle_oneway` | %1$s · One way · %2$s · %3$s | %1$s · 单程 · %2$s · %3$s |
| `plural\|trip_nights` | %d nights | %d 晚 |
| `string\|trip_price_round` | %1$s round trip | 往返 %1$s |
| `string\|trip_price_oneway` | %1$s one way | 单程 %1$s |
| `string\|trip_price_none` | No price | 暂无价格 |
| `string\|book` | Book | 预订 |
| `string\|more_options` | More options | 更多选项 |
| `string\|refresh_price` | Refresh price | 刷新价格 |
| `string\|delete_trip` | Delete trip | 删除行程 |
| `string\|tap_again_delete` | Tap again to delete | 再点一次即可删除 |
| `string\|price_checked` | Price checked: %1$s | 已查询价格：%1$s |
| `string\|price_not_listed_from` | This flight isn't listed now. Fares start at %1$s. | 这个航班目前不在搜索结果中。票价 %1$s 起。 |
| `string\|price_not_listed` | This flight isn't listed now. | 这个航班目前不在搜索结果中。 |
| `string\|price_check_failed` | Couldn't check the price. Try again later. | 无法查询价格，请稍后重试。 |
| `string\|departing` | Departing · %1$s | 去程 · %1$s |
| `string\|returning` | Returning · %1$s | 返程 · %1$s |
| `string\|return_on_google` | Pick your return flight on Google Flights. Book opens the return flights for this outbound. | 在 Google 航班上选择你的返程航班。点“预订”会打开这趟去程对应的返程航班。 |
| `string\|flight_times` | %1$s → %2$s | %1$s → %2$s |
| `string\|flight_times_next_day` | %1$s → %2$s +%3$d | %1$s → %2$s +%3$d |
| `string\|flight_detail` | %1$s · %2$s · %3$s · %4$s → %5$s | %1$s · %2$s · %3$s · %4$s → %5$s |
| `string\|notes` | Notes | 备注 |
| `string\|notes_hint` | Add a note for this trip | 为这次行程添加备注 |
| `string\|notes_edited` | Edited %1$s | 编辑于 %1$s |
| `string\|when_you_land` | When you land | 落地之后 |
| `string\|local_time` | Local time | 当地时间 |
| `plural\|local_ahead_h` | %1$d hours ahead of %2$s | 比%2$s快 %1$d 小时 |
| `plural\|local_behind_h` | %1$d hours behind %2$s | 比%2$s慢 %1$d 小时 |
| `string\|local_ahead_hm` | %1$d h %2$d m ahead of %3$s | 比%3$s快 %1$d 小时 %2$d 分钟 |
| `string\|local_behind_hm` | %1$d h %2$d m behind %3$s | 比%3$s慢 %1$d 小时 %2$d 分钟 |
| `string\|local_same` | Same time as %1$s | 与%1$s时间相同 |
| `string\|money` | Money | 货币 |
| `string\|money_value` | %1$s (%2$s) | %1$s（%2$s） |
| `string\|line_just_saved` | Saved just now | 刚刚保存 |
| `string\|line_saved_today` | Saved today | 今天保存 |
| `string\|line_saved_on` | Saved %1$s | 保存于 %1$s |
| `string\|line_down` | ↓ %1$s since %2$s | ↓ %1$s（%2$s以来） |
| `string\|line_up` | ↑ %1$s since %2$s | ↑ %1$s（%2$s以来） |
| `string\|line_same` | Same since %1$s | 价格未变（%1$s以来） |
| `string\|line_not_listed` | Not listed %1$s | %1$s未查到此航班 |
| `string\|line_no_price` | No price | 暂无价格 |
| `string\|line_dates_passed` | Dates passed | 日期已过 |
| `string\|tab_overview` | Overview | 概览 |
| `string\|tab_things` | Things to do | 游玩推荐 |
| `string\|filter_all` | All | 全部 |
| `string\|filter_food` | Food | 美食 |
| `string\|filter_museums` | Museums | 博物馆 |
| `string\|filter_landmarks` | Landmarks | 地标 |
| `string\|filter_parks` | Parks | 公园 |
| `string\|filter_beaches` | Beaches | 海滩 |
| `string\|filter_shopping` | Shopping | 购物 |
| `string\|filter_nightlife` | Nightlife | 夜生活 |
| `string\|filter_entertainment` | Entertainment | 娱乐 |
| `string\|filter_hotels` | Hotels | 酒店 |
| `string\|filter_transit` | Transit | 交通 |
| `string\|about_attribution` | From Wikivoyage · CC BY-SA 4.0 | 来自维基导游 · CC BY-SA 4.0 |
| `string\|from_airport` | From the airport | 距机场 |
| `string\|from_airport_value` | %1$s %2$s | %1$s %2$s |
| `string\|place_meta` | %1$s · %2$s | %1$s · %2$s |
| `string\|place_rating` | ★ %1$s (%2$s) | ★ %1$s (%2$s) |
| `string\|place_rating_only` | ★ %1$s | ★ %1$s |
| `string\|place_open` | Open on Google Maps | 在 Google 地图中打开 |
| `string\|places_footer` | Distances from %1$s · places, photos and ratings from Google Maps, through SerpApi | 距离从 %1$s 算起 · 地点、照片和评分来自 Google 地图，经由 SerpApi 获取 |
| `string\|places_failed` | Couldn't load places. They'll load the next time you open this trip. | 无法加载地点。下次打开这个行程时会再加载。 |
| `string\|places_off` | Add your SerpApi key in Settings to see places here. | 在设置中添加你的 SerpApi 密钥，即可在这里查看地点。 |
| `string\|places_none` | No places found near %1$s. | %1$s 附近没有找到地点。 |
| `string\|credit_guides` | Travel guides: Wikivoyage (CC BY-SA 4.0) | 旅行指南：维基导游（CC BY-SA 4.0） |
| `string\|credit_places` | Places, photos and ratings: Google Maps, through SerpApi | 地点、照片和评分：Google 地图，经由 SerpApi |
| `string\|tab_plan` | Plan my trip | 规划行程 |
| `string\|plan_ask_title` | How many days are you staying? | 你打算待几天？ |
| `string\|plan_ask_body` | World Hop drafts a day-by-day plan from your flights and the places in Things to do. You can move anything around afterwards. | World Hop 会根据你的航班和“游玩推荐”中的地点，起草一份逐日行程。之后你可以随意调整。 |
| `string\|plan_ask_body_flights` | World Hop drafts a day-by-day plan from your flights. You can move anything around afterwards. | World Hop 会根据你的航班起草一份逐日行程。之后你可以随意调整。 |
| `string\|plan_ask_body_dates` | World Hop drafts a day-by-day plan from your dates and the places in Things to do. You can move anything around afterwards. | World Hop 会根据你的日期和“游玩推荐”中的地点，起草一份逐日行程。之后你可以随意调整。 |
| `string\|plan_ask_body_dates_only` | World Hop drafts a day-by-day plan from your dates. You can move anything around afterwards. | World Hop 会根据你的日期起草一份逐日行程。之后你可以随意调整。 |
| `string\|plan_ask_body_guide` | Chupi lays out your days from its built-in guide. You can move anything around afterwards. | Chupi 会用它的内置指南为你安排每一天。之后你可以随意调整。 |
| `string\|plan_guide_note` | Planned on this headset from Chupi's guide. Works offline. | 根据 Chupi 的指南在这台头显上规划。离线可用。 |
| `string\|plan_ask_body_guide_key` | Chupi lays out your days from its built-in guide. Add your Anthropic key in Settings to plan with AI instead. | Chupi 会用它的内置指南为你安排每一天。在设置中添加你的 Anthropic 密钥，即可改用 AI 规划。 |
| `string\|plan_guide_note_key` | Planned on this headset from Chupi's guide. Add your Anthropic key in Settings to plan with AI. | 根据 Chupi 的指南在这台头显上规划。在设置中添加你的 Anthropic 密钥，即可用 AI 规划。 |
| `string\|plan_dates_round` | Your dates: %1$s – %2$s | 你的日期：%1$s – %2$s |
| `string\|plan_dates_oneway` | Leaving %1$s | 出发日期：%1$s |
| `string\|plan_range_round_dates` | %1$s – %2$s · from your dates | %1$s – %2$s · 根据你的日期 |
| `string\|plan_range_oneway_dates` | %1$s · from your date | %1$s · 根据你的日期 |
| `string\|plan_days_label` | Number of days | 天数 |
| `string\|plan_flights_round` | Your flights: %1$s – %2$s | 你的航班：%1$s – %2$s |
| `string\|plan_flights_oneway` | Your flight: %1$s | 你的航班：%1$s |
| `string\|plan_button` | Plan my trip | 规划行程 |
| `string\|plan_ai_note` | Planned with AI from your trip's dates and places. | 由 AI 根据你行程的日期和地点规划。 |
| `string\|plan_ai_note_flights` | Planned with AI from your trip's dates. | 由 AI 根据你行程的日期规划。 |
| `string\|plan_range_round` | %1$s – %2$s · from your flights | %1$s – %2$s · 根据你的航班 |
| `string\|plan_range_oneway` | %1$s · from your flight | %1$s · 根据你的航班 |
| `string\|plan_again` | Plan again | 重新规划 |
| `string\|plan_summary` | %1$s · %2$s | %1$s · %2$s |
| `plural\|plan_days_n` | %d days | %d 天 |
| `plural\|plan_stops_n` | %d stops | %d 站 |
| `string\|plan_page` | Days %1$d–%2$d of %3$d | 第 %1$d–%2$d 天，共 %3$d 天 |
| `string\|plan_page_one` | Day %1$d of %2$d | 第 %1$d 天，共 %2$d 天 |
| `string\|plan_earlier` | Earlier days | 前面几天 |
| `string\|plan_later` | Later days | 后面几天 |
| `string\|plan_day` | Day %1$d | 第 %1$d 天 |
| `string\|plan_free_day` | A free day. Nothing planned. | 自由活动日，暂无安排。 |
| `string\|plan_footer` | Suggested by AI from your flights and the places in Things to do. Check opening hours and book tours before you go. | 由 AI 根据你的航班和“游玩推荐”中的地点给出建议。出发前请确认开放时间，并提前预订游览项目。 |
| `string\|plan_footer_flights` | Suggested by AI from your flights. Check opening hours and book tours before you go. | 由 AI 根据你的航班给出建议。出发前请确认开放时间，并提前预订游览项目。 |
| `string\|plan_footer_dates` | Suggested by AI from your dates and the places in Things to do. Check opening hours and book tours before you go. | 由 AI 根据你的日期和“游玩推荐”中的地点给出建议。出发前请确认开放时间，并提前预订游览项目。 |
| `string\|plan_footer_dates_only` | Suggested by AI from your dates. Check opening hours and book tours before you go. | 由 AI 根据你的日期给出建议。出发前请确认开放时间，并提前预订游览项目。 |
| `string\|plan_arrival_time` | %1$s · Your flight | %1$s · 你的航班 |
| `string\|plan_arrival_title` | Land at %1$s | 抵达 %1$s |
| `string\|plan_arrival_detail_plain` | From %1$s · stays put | 从%1$s起飞 · 位置固定 |
| `string\|plan_departure_time` | Your flight home | 回程航班 |
| `string\|plan_departure_title` | Fly home from %1$s | 从 %1$s 返程 |
| `string\|plan_departure_detail` | To %1$s · stays put | 飞往%1$s · 位置固定 |
| `string\|plan_departure_detail_plain` | Stays put | 位置固定 |
| `string\|plan_stays_put` | Stays put | 位置固定 |
| `string\|plan_time_early_morning` | Early morning | 清晨 |
| `string\|plan_time_morning` | Morning | 上午 |
| `string\|plan_time_late_morning` | Late morning | 临近中午 |
| `string\|plan_time_midday` | Midday | 中午 |
| `string\|plan_time_afternoon` | Afternoon | 下午 |
| `string\|plan_time_evening` | Evening | 傍晚 |
| `string\|plan_time_night` | Night | 夜晚 |
| `string\|plan_meal_breakfast` | Breakfast | 早餐 |
| `string\|plan_meal_lunch` | Lunch | 午餐 |
| `string\|plan_meal_dinner` | Dinner | 晚餐 |
| `string\|plan_planning` | Planning %1$s. This can take a minute. | 正在规划 %1$s的行程，可能需要一分钟。 |
| `string\|plan_try_again` | Try again | 重试 |
| `string\|plan_off` | Plan my trip uses World Hop's AI planner, which is off in this build. | “规划行程”使用 World Hop 的 AI 规划服务，该服务在此版本中已关闭。 |
| `string\|plan_failed_again` | Couldn't plan again. %1$s | 无法重新规划。%1$s |
| `string\|plan_hint` | Pinch and hold a stop to move it | 捏合并按住一站即可移动 |
| `string\|plan_stop_label` | %1$s, %2$s. Pinch and hold to move. | %1$s，%2$s。捏合并按住即可移动。 |
| `string\|plan_moving` | Moving %1$s from Day %2$d to Day %3$d | 正在把“%1$s”从第 %2$d 天移到第 %3$d 天 |
| `string\|plan_moving_nowhere` | Moving %1$s from Day %2$d | 正在移动第 %2$d 天的“%1$s” |
| `string\|plan_removing` | Removing %1$s | 正在移除“%1$s” |
| `string\|plan_drop_here` | Drop here | 放到这里 |
| `string\|plan_drop_remove` | Drop here to remove | 放到这里即可移除 |
| `string\|plan_moved` | Moved to Day %1$d | 已移到第 %1$d 天 |
| `string\|plan_removed` | Stop removed | 已移除这一站 |
| `string\|plan_again_armed` | Tap again to replace your changes | 再点一次将覆盖你的修改 |
| `string\|plan_add_stop` | Add a stop | 添加一站 |
| `string\|plan_add_stop_to` | Add a stop to Day %1$d | 在第 %1$d 天添加一站 |
| `string\|plan_add_field` | Name a stop | 输入这一站的名称 |
| `string\|plan_add_button` | Add | 添加 |
| `string\|plan_add_places` | From Things to do | 来自“游玩推荐” |
| `string\|plan_add_in_plan` | In your plan · Day %1$d | 已在行程中 · 第 %1$d 天 |
| `string\|plan_add_places_loading` | Loading places… | 正在加载地点… |
| `string\|plan_failed_http_401` | Claude didn't accept your key. Check it in Settings. | Claude 未接受你的密钥。请在设置中检查。 |
| `string\|plan_failed_http_429` | Too many plans at once. Try again in a minute. | 同时进行的规划太多，请一分钟后重试。 |
| `string\|plan_failed_overloaded` | Claude is busy right now. Try again in a minute. | Claude 现在很忙，请一分钟后重试。 |
| `string\|plan_failed_http` | Couldn't reach the planner. Try again. | 无法连接规划服务，请重试。 |
| `string\|plan_failed_timeout` | The planner took too long to answer. Try again. | 规划服务响应超时，请重试。 |
| `string\|plan_failed_offline` | You seem to be offline. Check the connection and try again. | 你似乎已离线。请检查网络连接后重试。 |
| `string\|plan_failed_prompt` | World Hop's planning prompt couldn't be used. Try updating World Hop. | World Hop 的规划提示词无法使用。请尝试更新 World Hop。 |
| `string\|plan_failed_declined` | Claude couldn't plan this trip. Try different days. | Claude 没能规划这趟旅行。换几天再试试。 |
| `string\|plan_failed_too_long` | That plan ran too long. Try fewer days. | 这份计划太长了。试试减少天数。 |
| `string\|plan_failed_parse` | The plan came back in a form World Hop can't read. Try again. | World Hop 无法读取返回的计划格式。请重试。 |
| `string\|credit_plans` | Trip plans: Claude, by Anthropic, with your own key | 行程规划：Anthropic 的 Claude，使用你自己的密钥 |
| `string\|landmarks_button` | Landmarks | 地标 |
| `string\|shelf_title` | Pick a destination | 选择目的地 |
| `plural\|shelf_count` | %1$d landmarks in %2$d cities · pinch one to see it in 3D | %2$d 座城市的 %1$d 个地标 · 捏合一个即可查看 3D 模型 |
| `string\|shelf_search` | Search landmarks | 搜索地标 |
| `string\|shelf_search_close` | Close the search | 关闭搜索 |
| `string\|shelf_region_all` | All | 全部 |
| `string\|shelf_region_americas` | Americas | 美洲 |
| `string\|shelf_region_europe` | Europe | 欧洲 |
| `string\|shelf_region_asia` | Asia | 亚洲 |
| `string\|shelf_region_middle_east` | Middle East | 中东 |
| `string\|shelf_region_africa` | Africa | 非洲 |
| `string\|shelf_region_oceania` | Oceania | 大洋洲 |
| `string\|shelf_more_airports` | +%1$d | +%1$d |
| `string\|shelf_more_landmarks` | +%1$d | +%1$d |
| `string\|shelf_card_open` | See %1$s in 3D | 查看%1$s的 3D 模型 |
| `string\|shelf_card_open_others` | See %1$s in 3D. Also here: %2$s. | 查看%1$s的 3D 模型。这里还有：%2$s。 |
| `string\|shelf_no_match` | No landmarks match “%1$s” | 没有与“%1$s”匹配的地标 |
| `string\|shelf_off` | The landmarks aren't available in this build. | 这个版本不提供地标。 |
| `string\|preview_turn` | Pinch and drag to turn it | 捏合并拖动即可旋转 |
| `string\|preview_loading` | Loading… | 正在加载… |
| `string\|preview_failed` | Couldn't load this landmark | 无法加载这个地标 |
| `string\|preview_back` | Back to all landmarks | 返回全部地标 |
| `string\|preview_more` | More in %1$s | %1$s的更多地标 |
| `string\|preview_fly_into` | Fly into | 抵达机场 |
| `string\|preview_set_destination` | Set as destination | 设为目的地 |
| `string\|preview_set_destination_at` | Set %1$s as destination | 将 %1$s 设为目的地 |
| `string\|preview_your_destination` | Your destination | 已设为目的地 |
| `string\|status_shelf_prompt` | Pick a landmark on the right, or pinch an airport on the globe | 在右侧选一个地标，或在地球上捏合一个机场 |
| `string\|status_destination_set` | %1$s is your destination. Now pick where you're flying from. | %1$s是你的目的地。接下来选择你的出发地。 |
| `string\|tour_welcome_title_chupi` | Hi, I'm Chupi! Let's plan your next trip together. | 嗨，我是 Chupi！一起来规划你的下一趟旅行吧！ |
| `string\|tour_welcome_title` | Let's plan your next trip. | 来规划你的下一趟旅行吧。 |
| `string\|tour_stage_place` | Pick a place | 选个地方 |
| `string\|tour_stage_flight` | Find a flight | 找个航班 |
| `string\|tour_stage_save` | Save your trip | 保存行程 |
| `string\|tour_stage_days` | Plan your days | 安排每一天 |
| `string\|tour_stage_place_detail` | A landmark, or any city on the globe | 一个地标，或地球上的任意城市 |
| `string\|tour_stage_flight_detail` | Fares from your airport, on your dates | 按你的日期，查从你的机场出发的票价 |
| `string\|tour_stage_days_detail` | A day-by-day plan for your trip | 为你的旅行排出每日行程 |
| `string\|tour_stage_save_detail` | Keep it in Trips, ready to book | 存进“行程”，随时可以预订 |
| `string\|tour_stage_days_detail_offline` | A day-by-day plan from Chupi's guide | 根据 Chupi 的指南排出每日行程 |
| `string\|tour_stage_numbered` | %1$d · %2$s | %1$d · %2$s |
| `string\|tour_welcome_skip` | Not now | 以后再说 |
| `string\|tour_welcome_start` | Let's plan a trip | 开始规划 |
| `string\|tour_welcome_note` | About two minutes. Replay it any time from Settings. | 大约两分钟。随时可在“设置”中重新体验。 |
| `string\|tour_step` | Step %1$d of %2$d: %3$s | 第 %1$d 步，共 %2$d 步：%3$s |
| `string\|tour_skip` | Skip | 跳过 |
| `string\|tour_to_title` | Where would you like to go? | 你想去哪儿？ |
| `string\|tour_to_body` | Pinch a landmark on the right to see it in 3D, or pinch a gold dot on the globe. | 捏合右侧的地标查看 3D 模型，或捏合地球上的金色圆点。 |
| `string\|tour_from_title` | %1$s, great pick! | %1$s，好眼光！ |
| `string\|tour_from_body` | Where are you flying from? Pinch your home airport on the globe, or type it in From. | 你从哪里出发？在地球上捏合你家附近的机场，或在“出发地”中输入。 |
| `string\|tour_from_next` | Next: your dates, then Search. | 接下来：选日期，然后捏合“搜索”。 |
| `string\|tour_dates_title` | When are you going? | 你打算什么时候去？ |
| `string\|tour_dates_body` | Pinch your first day, then your last. Flying one way? Switch at the top. | 先捏合出发日，再捏合返程日。只飞单程？在顶部切换。 |
| `string\|tour_search_title` | All set! | 一切就绪！ |
| `string\|tour_search_body_offline` | Pinch Save plan to keep %1$s in your trips. | 捏合“保存计划”，把%1$s存进你的行程。 |
| `string\|tour_search_body_browser` | Pinch Search to open flights to %1$s on %2$s. | 捏合“搜索”，在“%2$s”中打开飞往%1$s的航班。 |
| `string\|tour_done_title` | Here are your flights! | 航班找到啦！ |
| `string\|tour_done_body` | Pinch the bookmark on one you like to save your trip. Then we'll plan your days. | 看中哪个，就捏合它的书签图标来保存行程。然后我们一起安排每一天。 |
| `string\|tour_done_title_loading` | Looking for flights… | 正在查找航班… |
| `string\|tour_done_title_failed` | The fares didn't come through this time. | 这次没能拿到票价。 |
| `string\|tour_done_body_failed` | Pinch Search to try again, or open Google Flights from the results. | 捏合“搜索”重试，或从结果中打开 Google 航班。 |
| `string\|tour_done_title_browser` | Your flights to %1$s are open in your browser. | 飞往%1$s的航班已在浏览器中打开。 |
| `string\|tour_done_body_browser` | When you're back, your search is in Recent searches: pinch From or To while it's empty. | 回来后，你的搜索会在“最近搜索”里：在“出发地”或“目的地”为空时捏合它即可。 |
| `string\|tour_saved_title` | Your trip to %1$s is saved! | 你的%1$s之旅已保存！ |
| `string\|tour_saved_body_chupi` | Pinch Plan my trip and I'll lay out your days. Pinch me any time you want ideas. | 捏合“规划行程”，我来帮你安排每一天。想要点子的时候，随时捏合我。 |
| `string\|tour_saved_body` | Pinch Plan my trip for a day-by-day plan of your trip. | 捏合“规划行程”，为你的旅行排出每日行程。 |
| `string\|tour_saved_body_chupi_offline` | Pinch Plan my trip and I'll lay out your days from my guide. Book your flights from Trips when you're ready. | 捏合“规划行程”，我会根据我的指南帮你安排每一天。准备好后，就在“行程”里预订航班吧。 |
| `string\|tour_saved_body_offline` | Pinch Plan my trip for a day-by-day plan from Chupi's guide. Book your flights from Trips when you're ready. | 捏合“规划行程”，根据 Chupi 的指南排出每日行程。准备好后，就在“行程”里预订航班吧。 |
| `string\|tour_talk_note` | Can't see Chupi later? Pinch %1$s, on the left. | 之后找不到 Chupi？捏合左侧的“%1$s”。 |
| `string\|globe_title` | Plan your trip | 规划你的旅行 |
| `string\|globe_title_to` | Plan your trip to %1$s | 规划你的%1$s之旅 |
| `string\|settings_help` | Help | 帮助 |
| `string\|settings_replay_tour` | Plan a trip with Chupi | 和 Chupi 一起规划旅行 |
| `string\|settings_replay_tour_detail` | Pick a place, find a flight, plan your days | 选个地方、找个航班、安排每一天 |
| `string\|finder_offer_body` | Not sure? Answer four quick questions and I'll suggest a place and the best time to be there. | 还没想好？回答四个小问题，我就给你推荐一个地方，还有去那儿的最佳时间。 |
| `string\|finder_help_me` | Help me pick | 帮我挑 |
| `string\|finder_know_where` | I know where I'm going | 我知道去哪儿 |
| `string\|finder_look_around` | I'll look around | 我先随便看看 |
| `string\|finder_offline_note` | Works offline. Pinch me any time to pick again. | 离线也能用。随时捏合我，重新挑选。 |
| `string\|finder_resume_title` | Your picks are still here | 你的推荐还在这儿 |
| `string\|finder_see_picks` | See my picks | 看看推荐 |
| `string\|finder_pick_again` | Pick again | 重新挑选 |
| `string\|finder_question` | Question %1$d of %2$d | 第 %1$d 题，共 %2$d 题 |
| `string\|finder_q1` | Where do you fly from? | 你从哪里出发？ |
| `string\|finder_q1_body` | Pinch your airport on the globe, or tap one. | 在地球上捏合你的机场，或从下面点选一个。 |
| `string\|finder_q1_note` | Suggested from your time zone. No location needed. | 根据你的时区推荐，无需定位。 |
| `string\|finder_home` | %1$s · %2$s | %1$s · %2$s |
| `string\|finder_somewhere_else` | Somewhere else | 其他地方 |
| `string\|finder_from_hint` | Type a city or airport code | 输入城市或机场代码 |
| `string\|finder_from_none` | No airport found. Try a city or a 3-letter code. | 没找到机场。试试城市名或 3 位字母代码。 |
| `string\|finder_from_close` | Close the airport search | 关闭机场搜索 |
| `string\|finder_q2` | Who's coming, and how far would you fly? | 谁和你同行？你愿意飞多远？ |
| `string\|finder_who` | Who's coming | 和谁去 |
| `string\|finder_who_solo` | Just me | 一个人 |
| `string\|finder_who_family` | Family | 家人 |
| `string\|finder_who_friends` | Friends | 朋友 |
| `string\|finder_reach` | How far you'd fly | 愿意飞多远 |
| `string\|finder_reach_short` | Under 4 h | 4 小时内 |
| `string\|finder_reach_mid` | 4 to 8 h | 4–8 小时 |
| `string\|finder_reach_any` | Anywhere | 多远都行 |
| `string\|finder_reach_note` | Flight times are estimated from the distance. | 飞行时间按距离估算。 |
| `string\|finder_q3` | What do you love on a trip, and what weather? | 旅行时你最爱什么？喜欢什么天气？ |
| `string\|finder_styles` | What you love · pick any | 你的最爱 · 可多选 |
| `string\|finder_style_beaches` | Beaches | 海滩 |
| `string\|finder_style_cities` | Big cities | 大都市 |
| `string\|finder_style_nature` | Nature | 自然 |
| `string\|finder_style_food` | Food & markets | 美食与市集 |
| `string\|finder_style_history` | History & culture | 历史与文化 |
| `string\|finder_style_snow` | Snow & mountains | 冰雪与高山 |
| `string\|finder_weather` | Weather | 天气 |
| `string\|finder_weather_warm` | Warm | 温暖 |
| `string\|finder_weather_mild` | Mild | 温和 |
| `string\|finder_weather_cool` | Cool | 凉爽 |
| `string\|finder_weather_any` | Any | 不限 |
| `string\|finder_q4` | When could you go, and for how long? | 你什么时候能去？去多久？ |
| `string\|finder_months` | Months | 月份 |
| `string\|finder_any_time` | Any time | 随时都行 |
| `string\|finder_length` | How long | 去多久 |
| `string\|finder_length_weekend` | Long weekend | 长周末 |
| `string\|finder_length_week` | 1 week | 1 周 |
| `string\|finder_length_two_weeks` | 2 weeks | 2 周 |
| `string\|finder_back` | Back | 返回 |
| `string\|finder_next` | Next | 下一步 |
| `plural\|finder_next_picked` | Next · %1$d picked | 下一步 · 已选 %1$d 项 |
| `string\|finder_picks_title` | Here are my picks! | 我帮你挑好啦！ |
| `string\|finder_picks_best` | %1$s is at its best in %2$s. | %2$s是%1$s最美的时节。 |
| `string\|finder_picks_relaxed` | Nothing great was that close, so I looked a little farther. | 近处没有特别合适的地方，所以我往远处多找了找。 |
| `string\|finder_part_early` | early | 上旬 |
| `string\|finder_part_mid` | mid | 中旬 |
| `string\|finder_part_late` | late | 下旬 |
| `string\|finder_tell` | Tell me about %1$s | 介绍一下%1$s |
| `string\|finder_others` | Show me others | 换几个看看 |
| `string\|finder_closer` | Somewhere closer | 找近一点的 |
| `string\|finder_detail_peak` | Catch the %1$s at their peak | 赶上%1$s的最佳时节 |
| `string\|finder_detail_title` | %1$s in %2$s | %2$s的%1$s |
| `string\|finder_detail_body` | I'd go %1$s. | 要是我，就挑这几天去：%1$s。 |
| `string\|finder_detail_outside` | Your months are past booking, so here's the next good time. | 你选的月份已经订不到了，所以给你找了下一个好时节。 |
| `string\|finder_back_to_picks` | Back to my picks | 返回推荐 |
| `string\|finder_ready_title` | Your trip is set up! | 行程安排好啦！ |
| `string\|finder_ready_body` | Search round-trip fares for %1$s → %2$s, %3$s? It uses one of your searches. | 要搜索%1$s → %2$s（%3$s）的往返票价吗？这会用掉一次搜索次数。 |
| `string\|finder_ready_body_browser` | Search %1$s → %2$s, %3$s? It opens %4$s. | 要搜索%1$s → %2$s（%3$s）吗？将打开“%4$s”。 |
| `string\|finder_not_now` | Not now | 以后再说 |
| `string\|finder_search` | Search | 搜索 |
| `string\|finder_ready_note` | Searching fares needs the internet. Everything before this works offline. | 搜索票价需要联网。在这之前的步骤都能离线完成。 |
| `string\|finder_ready_body_offline` | Save %1$s → %2$s, %3$s to your trips? You can book it from there. | 要把%1$s → %2$s（%3$s）存进你的行程吗？之后可以在那里预订。 |
| `string\|finder_save_plan` | Save plan | 保存计划 |
| `string\|finder_ready_note_offline` | Saving works offline. Booking opens Google Flights. | 离线也能保存。预订会打开 Google 航班。 |
| `string\|finder_dates_range` | %1$s – %2$s | %1$s – %2$s |
| `string\|picks_label` | Picked by Chupi | Chupi 为你精选 |
| `string\|picks_title` | Where to go | 去哪儿玩 |
| `string\|picks_title_season` | Where to go this %1$s | 这个%1$s去哪儿玩 |
| `string\|picks_title_months` | Where to go in %1$s | %1$s去哪儿玩 |
| `string\|picks_season_spring` | spring | 春天 |
| `string\|picks_season_summer` | summer | 夏天 |
| `string\|picks_season_autumn` | fall | 秋天 |
| `string\|picks_season_winter` | winter | 冬天 |
| `string\|picks_edit` | Edit answers | 修改答案 |
| `string\|picks_best_match` | Best match | 最佳匹配 |
| `string\|picks_best_time` | Best time | 最佳时间 |
| `string\|picks_on_globe` | Shown on the globe | 已在地球上标出 |
| `string\|picks_place_line` | %1$s · %2$s | %1$s · %2$s |
| `string\|picks_open` | Tell me about %1$s | 介绍一下%1$s |
| `string\|picks_months_label` | Best months for %1$s: %2$s. Your months are highlighted. | %1$s的最佳月份：%2$s。你选的月份已高亮显示。 |
| `string\|picks_footnote` | Picked from World Hop's built-in guide, right on your headset. Taller bars mean a better time to go, and your months are highlighted. Best times shift a little each year. | 选自 World Hop 的内置指南，全程在你的头显上完成。柱子越高越适合出行，你选的月份已高亮显示。最佳时间每年会略有变化。 |
| `string\|picks_none` | No picks yet. Answer Chupi's questions to see some. | 还没有推荐。回答 Chupi 的问题就能看到。 |
| `string\|picks_from` | From %1$s | 从 %1$s 出发 |
| `string\|picks_dates_title` | Chupi's dates for you | Chupi 为你挑的日期 |
| `string\|picks_dates_peak` | %1$s at their peak | 正值%1$s最佳时节 |
| `string\|picks_dates_best` | The best fit for your months | 最符合你选的月份 |
| `string\|picks_dates_next` | The next good time | 下一个好时节 |
| `string\|picks_dates_other` | Another good time | 另一个好时节 |
| `string\|picks_dates_chupis` | Chupi's pick | Chupi 推荐 |
| `plural\|picks_nights` | %1$d nights | %1$d 晚 |
| `string\|picks_back` | Back to the picks | 返回推荐 |

## Chupi's guide (196, 4 flagged)

| Key | English | Chinese |
| --- | --- | --- |
| `place\|dallas-fort-worth\|pitch` | Barbecue, the Stockyards' cowboys and big museums, best in spring and fall. | ⚑ Stockyards 译作“牲畜交易场”，与地标 fort-worth-stockyards 一致；无通行中文名<br>得州烧烤、牲畜交易场的牛仔和大型博物馆，春秋两季最舒适。 |
| `place\|shenzhen\|pitch` | A young city of skyscrapers, tech markets and parks, minutes from Hong Kong. | ⚑ 句中的 Hong Kong 写作“香港”（内地行文惯例），未写“中国香港”<br>摩天楼林立的年轻城市，电子市场与公园遍布，离香港仅几分钟路程。 |
| `place\|honolulu\|name` | Honolulu | ⚑ 新华标准译名为“火奴鲁鲁”，这里用更常见的“檀香山”<br>檀香山 |
| `place\|hong-kong\|name` | Hong Kong | ⚑ 城市名用“香港”，国家和地区一行用“中国香港”<br>香港 |
| `place\|seattle\|name` | Seattle | 西雅图 |
| `place\|seattle\|country` | United States | 美国 |
| `place\|seattle\|pitch` | Pike Place, the Space Needle and mountain views, at their best in sunny summers. | 派克市场、太空针塔和远山美景，晴朗的夏天最迷人。 |
| `place\|tijuana\|name` | Tijuana | 蒂华纳 |
| `place\|tijuana\|country` | Mexico | 墨西哥 |
| `place\|tijuana\|pitch` | Tacos, craft beer and Avenida Revolución, with Baja's wine country close by. | 塔可、精酿啤酒和革命大道，下加利福尼亚的葡萄酒产区近在咫尺。 |
| `place\|los-angeles\|name` | Los Angeles | 洛杉矶 |
| `place\|los-angeles\|country` | United States | 美国 |
| `place\|los-angeles\|pitch` | Beaches, Hollywood, Griffith's views and food from every corner of the world. | 海滩、好莱坞、格里菲斯天文台的美景，还有来自世界各地的美食。 |
| `place\|paris\|name` | Paris | 巴黎 |
| `place\|paris\|country` | France | 法国 |
| `place\|paris\|pitch` | Cafés, the Louvre and evening walks by the Seine, loveliest in late spring. | 咖啡馆、卢浮宫和塞纳河畔的傍晚漫步，暮春时节最迷人。 |
| `place\|london\|name` | London | 伦敦 |
| `place\|london\|country` | United Kingdom | 英国 |
| `place\|london\|pitch` | Royal palaces, free museums and West End shows, with long summer evenings. | 皇家宫殿、免费博物馆和西区演出，还有漫长的夏日傍晚。 |
| `place\|dubai\|name` | Dubai | 迪拜 |
| `place\|dubai\|country` | United Arab Emirates | 阿拉伯联合酋长国 |
| `place\|dubai\|pitch` | Skyline views, desert dunes and warm beaches, best in the mild winter months. | 天际线美景、沙漠沙丘和温暖的海滩，冬季气候宜人，最宜前往。 |
| `place\|tokyo\|name` | Tokyo | 东京 |
| `place\|tokyo\|country` | Japan | 日本 |
| `place\|tokyo\|pitch` | Ramen, sushi and old temples, with cherry blossoms each spring. | 拉面、寿司和古老寺庙，每年春天还有樱花盛开。 |
| `place\|tokyo\|peak0` | cherry blossoms | 樱花 |
| `place\|tokyo\|peak1` | autumn leaves | 红叶 |
| `place\|kuala-lumpur\|name` | Kuala Lumpur | 吉隆坡 |
| `place\|kuala-lumpur\|country` | Malaysia | 马来西亚 |
| `place\|kuala-lumpur\|pitch` | Street food, the Petronas Towers and the Batu Caves, warm all year. | 街头小吃、石油双塔和黑风洞，一年四季都很温暖。 |
| `place\|istanbul\|name` | Istanbul | 伊斯坦布尔 |
| `place\|istanbul\|country` | Turkey | 土耳其 |
| `place\|istanbul\|pitch` | Hagia Sophia, the Grand Bazaar's stalls and ferries across the Bosphorus. | 圣索菲亚大教堂、大巴扎的摊铺，还有横渡博斯普鲁斯海峡的渡轮。 |
| `place\|istanbul\|peak0` | tulips | 郁金香 |
| `place\|singapore\|name` | Singapore | 新加坡 |
| `place\|singapore\|country` | Singapore | 新加坡 |
| `place\|singapore\|pitch` | Hawker food, Gardens by the Bay and a skyline that glows every night. | 小贩中心美食、滨海湾花园，还有夜夜璀璨的天际线。 |
| `place\|chicago\|name` | Chicago | 芝加哥 |
| `place\|chicago\|country` | United States | 美国 |
| `place\|chicago\|pitch` | Architecture by the lake, deep-dish pizza, blues clubs and summer festivals. | 湖畔建筑、深盘披萨、蓝调酒吧和夏日节庆。 |
| `place\|beijing\|name` | Beijing | 北京 |
| `place\|beijing\|country` | China | 中国 |
| `place\|beijing\|pitch` | The Forbidden City, the Great Wall and Peking duck, best in spring and fall. | 故宫、长城和北京烤鸭，春秋两季最宜出游。 |
| `place\|amsterdam\|name` | Amsterdam | 阿姆斯特丹 |
| `place\|amsterdam\|country` | Netherlands | 荷兰 |
| `place\|amsterdam\|pitch` | Canals, bikes and the Rijksmuseum, with tulip fields in bloom each April. | 运河、单车和荷兰国家博物馆，每年 4 月郁金香花田盛放。 |
| `place\|amsterdam\|peak0` | tulips | 郁金香 |
| `place\|atlanta\|name` | Atlanta | 亚特兰大 |
| `place\|atlanta\|country` | United States | 美国 |
| `place\|atlanta\|pitch` | Civil rights history, Southern cooking and leafy neighborhoods to wander. | 民权运动历史、美国南方菜，还有绿树成荫、适合漫步的街区。 |
| `place\|dallas-fort-worth\|name` | Dallas–Fort Worth | 达拉斯–沃思堡 |
| `place\|dallas-fort-worth\|country` | United States | 美国 |
| `place\|delhi\|name` | Delhi | 德里 |
| `place\|delhi\|country` | India | 印度 |
| `place\|delhi\|pitch` | Mughal monuments, spice markets and street food, best in the cool season. | 莫卧儿王朝古迹、香料市场和街头小吃，凉爽季节最适合游览。 |
| `place\|denver\|name` | Denver | 丹佛 |
| `place\|denver\|country` | United States | 美国 |
| `place\|denver\|pitch` | Red Rocks, craft beer and the Rockies close by, for summer hikes or winter skiing. | 红石剧场、精酿啤酒，落基山脉近在咫尺，夏季徒步，冬季滑雪。 |
| `place\|guangzhou\|name` | Guangzhou | 广州 |
| `place\|guangzhou\|country` | China | 中国 |
| `place\|guangzhou\|pitch` | The home of dim sum, with the Canton Tower and old Xiguan lanes to explore. | 广式点心的故乡，还有广州塔和西关老巷等你探索。 |
| `place\|madrid\|name` | Madrid | 马德里 |
| `place\|madrid\|country` | Spain | 西班牙 |
| `place\|madrid\|pitch` | The Prado, tapas bars and late nights out, loveliest in spring and fall. | 普拉多博物馆、塔帕斯小酒馆和热闹的深夜时光，春秋两季最迷人。 |
| `place\|seoul\|name` | Seoul | 首尔 |
| `place\|seoul\|country` | South Korea | 韩国 |
| `place\|seoul\|pitch` | Palaces, night markets and Korean barbecue, with cherry blossoms in April. | 宫殿、夜市和韩式烤肉，4 月还有樱花盛开。 |
| `place\|seoul\|peak0` | cherry blossoms | 樱花 |
| `place\|shanghai\|name` | Shanghai | 上海 |
| `place\|shanghai\|country` | China | 中国 |
| `place\|shanghai\|pitch` | The Bund's old facades facing a futuristic skyline, and soup dumplings. | 外滩的老建筑与对岸充满未来感的天际线相望，还有鲜美的小笼包。 |
| `place\|shenzhen\|name` | Shenzhen | 深圳 |
| `place\|shenzhen\|country` | China | 中国 |
| `place\|cancun\|name` | Cancún | 坎昆 |
| `place\|cancun\|country` | Mexico | 墨西哥 |
| `place\|cancun\|pitch` | Turquoise Caribbean beaches, cenotes and Mayan ruins, sunny in winter. | 碧蓝的加勒比海滩、天然井和玛雅遗址，冬季阳光明媚。 |
| `place\|los-cabos\|name` | Los Cabos | 洛斯卡沃斯 |
| `place\|los-cabos\|country` | Mexico | 墨西哥 |
| `place\|los-cabos\|pitch` | Desert meets sea: beaches, the Arch at Land's End and whales in winter. | 沙漠与大海交汇：海滩、天涯海角的拱门，冬季还能观鲸。 |
| `place\|los-cabos\|peak0` | whale sightings | 观鲸 |
| `place\|puerto-vallarta\|name` | Puerto Vallarta | 巴亚尔塔港 |
| `place\|puerto-vallarta\|country` | Mexico | 墨西哥 |
| `place\|puerto-vallarta\|pitch` | A cobbled old town, a seaside promenade and jungle-backed beaches. | 鹅卵石铺就的老城、海滨步道，还有背倚丛林的海滩。 |
| `place\|honolulu\|country` | United States | 美国 |
| `place\|honolulu\|pitch` | Waikiki's surf, Diamond Head hikes and Pearl Harbor, warm all year. | 威基基海滩的冲浪、钻石头山徒步和珍珠港，全年温暖。 |
| `place\|bali\|name` | Bali | 巴厘岛 |
| `place\|bali\|country` | Indonesia | 印度尼西亚 |
| `place\|bali\|pitch` | Temples, rice terraces and surf beaches, best in the dry season. | 寺庙、梯田和冲浪海滩，旱季去最好。 |
| `place\|phuket\|name` | Phuket | 普吉岛 |
| `place\|phuket\|country` | Thailand | 泰国 |
| `place\|phuket\|pitch` | Island beaches, limestone bays and Thai food, calm seas from December. | 海岛沙滩、石灰岩海湾和泰式美食，12 月起风平浪静。 |
| `place\|rio-de-janeiro\|name` | Rio de Janeiro | 里约热内卢 |
| `place\|rio-de-janeiro\|country` | Brazil | 巴西 |
| `place\|rio-de-janeiro\|pitch` | Copacabana, Sugarloaf at sunset and samba, under Christ the Redeemer. | 科帕卡巴纳海滩、夕阳下的面包山和桑巴，尽在救世基督像的守望之下。 |
| `place\|sydney\|name` | Sydney | 悉尼 |
| `place\|sydney\|country` | Australia | 澳大利亚 |
| `place\|sydney\|pitch` | The Opera House, harbor ferries and Bondi's surf, with mild winters. | 歌剧院、港湾渡轮和邦迪海滩的冲浪，冬季也很温和。 |
| `place\|barcelona\|name` | Barcelona | 巴塞罗那 |
| `place\|barcelona\|country` | Spain | 西班牙 |
| `place\|barcelona\|pitch` | Gaudí's buildings, tapas and city beaches, best in late spring and early fall. | 高迪的建筑、塔帕斯和城市海滩，暮春和初秋最宜前往。 |
| `place\|lisbon\|name` | Lisbon | 里斯本 |
| `place\|lisbon\|country` | Portugal | 葡萄牙 |
| `place\|lisbon\|pitch` | Tiled hills, trams and pastéis de nata, with beaches a short train ride away. | 瓷砖装点的山坡、电车和葡式蛋挞，坐一小段火车就到海滩。 |
| `place\|vancouver\|name` | Vancouver | 温哥华 |
| `place\|vancouver\|country` | Canada | 加拿大 |
| `place\|vancouver\|pitch` | Mountains, ocean and Stanley Park in one city, with Whistler's slopes close by. | 山、海与斯坦利公园汇聚一城，惠斯勒的雪道近在咫尺。 |
| `place\|reykjavik\|name` | Reykjavík | 雷克雅未克 |
| `place\|reykjavik\|country` | Iceland | 冰岛 |
| `place\|reykjavik\|pitch` | Waterfalls, geysers and hot springs, with northern lights on winter nights. | 瀑布、间歇泉和温泉，冬夜还能看到北极光。 |
| `place\|reykjavik\|peak0` | northern lights | 北极光 |
| `place\|queenstown\|name` | Queenstown | 皇后镇 |
| `place\|queenstown\|country` | New Zealand | 新西兰 |
| `place\|queenstown\|pitch` | Lakes, mountains and adventure: bungee and hikes in summer, skiing in winter. | 湖光山色与刺激冒险：夏季蹦极、徒步，冬季滑雪。 |
| `place\|cusco\|name` | Cusco | 库斯科 |
| `place\|cusco\|country` | Peru | 秘鲁 |
| `place\|cusco\|pitch` | The Inca capital and the gateway to Machu Picchu, best in the dry season. | 印加古都，也是前往马丘比丘的门户，旱季最宜前往。 |
| `place\|san-jose-costa-rica\|name` | San José | 圣何塞 |
| `place\|san-jose-costa-rica\|country` | Costa Rica | 哥斯达黎加 |
| `place\|san-jose-costa-rica\|pitch` | The gateway to rainforests, volcanoes and two coasts, dry from December to April. | 通往雨林、火山和两大海岸的门户，12 月至次年 4 月是旱季。 |
| `place\|nairobi\|name` | Nairobi | 内罗毕 |
| `place\|nairobi\|country` | Kenya | 肯尼亚 |
| `place\|nairobi\|pitch` | The safari gateway: Nairobi National Park, giraffes and the Masai Mara. | 游猎之旅的门户：内罗毕国家公园、长颈鹿和马赛马拉。 |
| `place\|nairobi\|peak0` | wildebeest crossings | 角马过河 |
| `place\|cape-town\|name` | Cape Town | 开普敦 |
| `place\|cape-town\|country` | South Africa | 南非 |
| `place\|cape-town\|pitch` | Table Mountain, penguin beaches and Cape winelands, at their best in summer. | 桌山、企鹅海滩和开普酒乡，夏季最美。 |
| `place\|cape-town\|peak0` | whale sightings | 观鲸 |
| `place\|banff\|name` | Banff | 班夫 |
| `place\|banff\|country` | Canada | 加拿大 |
| `place\|banff\|pitch` | Turquoise lakes and Rocky Mountain peaks, flying into Calgary. | 碧绿的湖泊与落基山群峰，飞到卡尔加里即可前往。 |
| `place\|salt-lake-city\|name` | Salt Lake City | 盐湖城 |
| `place\|salt-lake-city\|country` | United States | 美国 |
| `place\|salt-lake-city\|pitch` | Powder skiing half an hour from the airport, and red-rock parks in summer. | 离机场半小时就能滑粉雪，夏季还有红岩公园。 |
| `place\|zurich\|name` | Zurich | 苏黎世 |
| `place\|zurich\|country` | Switzerland | 瑞士 |
| `place\|zurich\|pitch` | A lakeside old town with the Alps close by, for hiking or skiing. | 湖畔老城，阿尔卑斯山近在咫尺，徒步滑雪两相宜。 |
| `place\|sapporo\|name` | Sapporo | 札幌 |
| `place\|sapporo\|country` | Japan | 日本 |
| `place\|sapporo\|pitch` | Miso ramen, powder snow and a winter festival of giant snow sculptures. | 味噌拉面、粉雪，还有展出巨型雪雕的冬日冰雪节。 |
| `place\|sapporo\|peak0` | snow sculptures | 雪雕 |
| `place\|lake-tahoe\|name` | Lake Tahoe | 太浩湖 |
| `place\|lake-tahoe\|country` | United States | 美国 |
| `place\|lake-tahoe\|pitch` | A clear alpine lake for summer beaches and hikes, and big ski resorts in winter. | 清澈的高山湖泊，夏季可玩沙滩、徒步，冬季有大型滑雪场。 |
| `place\|mexico-city\|name` | Mexico City | 墨西哥城 |
| `place\|mexico-city\|country` | Mexico | 墨西哥 |
| `place\|mexico-city\|pitch` | Tacos, markets and Aztec history, with jacarandas blooming purple in March. | 塔可、市集和阿兹特克历史，3 月满城盛开紫色的蓝花楹。 |
| `place\|mexico-city\|peak0` | jacarandas | 蓝花楹 |
| `place\|lima\|name` | Lima | 利马 |
| `place\|lima\|country` | Peru | 秘鲁 |
| `place\|lima\|pitch` | South America's food capital: ceviche, markets and cliffs over the Pacific. | 南美美食之都：酸橘汁腌鱼、市集和俯瞰太平洋的悬崖。 |
| `place\|bangkok\|name` | Bangkok | 曼谷 |
| `place\|bangkok\|country` | Thailand | 泰国 |
| `place\|bangkok\|pitch` | Temples, floating markets and the world's best street food, best in winter. | 寺庙、水上市场和世界顶级的街头小吃，冬季来最舒服。 |
| `place\|kyoto-osaka\|name` | Kyoto & Osaka | 京都与大阪 |
| `place\|kyoto-osaka\|country` | Japan | 日本 |
| `place\|kyoto-osaka\|pitch` | Kyoto's temples and gardens beside Osaka's street food, an hour apart. | 京都的寺庙与庭园，大阪的街头美食，两地相距仅一小时。 |
| `place\|kyoto-osaka\|peak0` | cherry blossoms | 樱花 |
| `place\|kyoto-osaka\|peak1` | autumn leaves | 红叶 |
| `place\|hong-kong\|country` | Hong Kong | 中国香港 |
| `place\|hong-kong\|pitch` | Dim sum, harbor views from the Peak and green hiking trails above the city. | 点心、太平山顶的海港美景，还有城市上方的绿色登山步道。 |
| `place\|new-orleans\|name` | New Orleans | 新奥尔良 |
| `place\|new-orleans\|country` | United States | 美国 |
| `place\|new-orleans\|pitch` | Jazz, Creole food and the French Quarter, best before the summer heat. | 爵士乐、克里奥尔美食和法国区，最好赶在夏季酷暑前去。 |
| `place\|rome\|name` | Rome | 罗马 |
| `place\|rome\|country` | Italy | 意大利 |
| `place\|rome\|pitch` | The Colosseum, the Vatican and pasta in piazzas, best in spring and fall. | 斗兽场、梵蒂冈和广场上的意面，春秋两季最好。 |
| `place\|athens\|name` | Athens | 雅典 |
| `place\|athens\|country` | Greece | 希腊 |
| `place\|athens\|pitch` | The Acropolis, tavernas and ferries to the islands, gentlest in spring and fall. | 卫城、希腊小酒馆和开往海岛的渡轮，春秋两季最为宜人。 |
| `place\|cairo\|name` | Cairo | 开罗 |
| `place\|cairo\|country` | Egypt | 埃及 |
| `place\|cairo\|pitch` | The Pyramids, the Egyptian Museum and the Nile, best in the cool months. | 金字塔、埃及博物馆和尼罗河，凉爽的月份最适合出游。 |
| `place\|prague\|name` | Prague | 布拉格 |
| `place\|prague\|country` | Czech Republic | 捷克 |
| `place\|prague\|pitch` | A fairy-tale old town, castle views and beer halls, with Christmas markets. | 童话般的老城、城堡美景和啤酒馆，还有圣诞市集。 |
| `place\|prague\|peak0` | Christmas markets | 圣诞市集 |
| `place\|vienna\|name` | Vienna | 维也纳 |
| `place\|vienna\|country` | Austria | 奥地利 |
| `place\|vienna\|pitch` | Palaces, coffee houses and concerts, with Christmas markets in December. | 宫殿、咖啡馆和音乐会，12 月还有圣诞市集。 |
| `place\|vienna\|peak0` | Christmas markets | 圣诞市集 |
| `place\|marrakech\|name` | Marrakech | 马拉喀什 |
| `place\|marrakech\|country` | Morocco | 摩洛哥 |
| `place\|marrakech\|pitch` | Souks, riads and spice-scented squares, with the Atlas Mountains on the horizon. | 集市、庭院民宿和飘着香料味的广场，阿特拉斯山脉就在天边。 |
| `place\|new-york\|name` | New York | 纽约 |
| `place\|new-york\|country` | United States | 美国 |
| `place\|new-york\|pitch` | Broadway, Central Park and food from everywhere, with holiday lights in December. | 百老汇、中央公园和各地美食，12 月还有节日灯饰。 |
| `place\|san-francisco\|name` | San Francisco | 旧金山 |
| `place\|san-francisco\|country` | United States | 美国 |
| `place\|san-francisco\|pitch` | The Golden Gate, cable cars and wine country close by, warmest in September. | 金门大桥、叮当车和近在咫尺的葡萄酒产区，9 月最温暖。 |
| `place\|toronto\|name` | Toronto | 多伦多 |
| `place\|toronto\|country` | Canada | 加拿大 |
| `place\|toronto\|pitch` | A city of neighborhoods by the lake, with Niagara Falls a day trip away. | 湖畔的特色街区之城，一日游就能往返尼亚加拉瀑布。 |
| `place\|buenos-aires\|name` | Buenos Aires | 布宜诺斯艾利斯 |
| `place\|buenos-aires\|country` | Argentina | 阿根廷 |
| `place\|buenos-aires\|pitch` | Tango, steak houses and grand avenues, with jacarandas in late spring. | 探戈、牛排馆和宏伟的林荫大道，暮春还有蓝花楹。 |
| `place\|buenos-aires\|peak0` | jacarandas | 蓝花楹 |

## The shelf (184, 9 flagged)

| Key | English | Chinese |
| --- | --- | --- |
| `landmark\|tijuana-arch` | Tijuana Arch | ⚑ 无通行中文名（Arco Monumental），按意译<br>蒂华纳拱门 |
| `landmark\|walt-disney-concert-hall` | Walt Disney Concert Hall | ⚑ “华特”是迪士尼公司在内地的官方用字；也有人写“沃尔特”<br>华特·迪士尼音乐厅 |
| `landmark\|burj-al-arab` | Burj Al Arab | ⚑ 俗称“帆船酒店”，也可直接用这个名字<br>阿拉伯塔酒店 |
| `landmark\|petronas-towers` | Petronas Towers | ⚑ 又称“双子塔”；马来西亚华文作“国油双峰塔”<br>吉隆坡石油双塔 |
| `city\|amsterdam\|label:AMS` | Schiphol | ⚑ 也作“斯希普霍尔机场”；用了内地航空公司常用的“史基浦”<br>史基浦机场 |
| `landmark\|canal-ring` | Canal Ring | ⚑ 无统一中文名，也作“运河带”“运河区”<br>运河环带 |
| `landmark\|reunion-tower` | Reunion Tower | ⚑ 中文名不统一，也作“团聚塔”<br>重聚塔 |
| `landmark\|fort-worth-stockyards` | Fort Worth Stockyards | ⚑ 无通行中文名，按意译；也作“沃思堡牲畜市场”<br>沃思堡牲畜交易场 |
| `landmark\|lotus-temple` | Lotus Temple | ⚑ 也作“莲花庙”，巴哈伊教称“灵曦堂”<br>莲花寺 |
| `city\|seattle\|name` | Seattle | 西雅图 |
| `city\|seattle\|place` | Seattle, Washington, USA | 美国华盛顿州西雅图 |
| `city\|seattle\|label:SEA` | Seattle–Tacoma | 西雅图–塔科马机场 |
| `landmark\|space-needle` | Space Needle | 太空针塔 |
| `city\|tijuana\|name` | Tijuana | 蒂华纳 |
| `city\|tijuana\|place` | Tijuana, Baja California, Mexico | 墨西哥下加利福尼亚州蒂华纳 |
| `city\|tijuana\|label:TIJ` | Tijuana Intl | 蒂华纳国际机场 |
| `city\|los-angeles\|name` | Los Angeles | 洛杉矶 |
| `city\|los-angeles\|place` | Los Angeles, California, USA | 美国加利福尼亚州洛杉矶 |
| `city\|los-angeles\|label:LAX` | Los Angeles Intl | 洛杉矶国际机场 |
| `city\|los-angeles\|label:BUR` | Burbank | 伯班克机场 |
| `city\|los-angeles\|label:LGB` | Long Beach | 长滩机场 |
| `city\|los-angeles\|label:SNA` | Orange County | 橙县机场 |
| `city\|los-angeles\|label:ONT` | Ontario | 安大略机场 |
| `landmark\|griffith-observatory` | Griffith Observatory | 格里菲斯天文台 |
| `city\|paris\|name` | Paris | 巴黎 |
| `city\|paris\|place` | Paris, France | 法国巴黎 |
| `city\|paris\|label:CDG` | Charles de Gaulle | 戴高乐机场 |
| `city\|paris\|label:ORY` | Orly | 奥利机场 |
| `landmark\|eiffel-tower` | Eiffel Tower | 埃菲尔铁塔 |
| `landmark\|arc-de-triomphe` | Arc de Triomphe | 凯旋门 |
| `landmark\|notre-dame` | Notre Dame | 巴黎圣母院 |
| `city\|london\|name` | London | 伦敦 |
| `city\|london\|place` | London, United Kingdom | 英国伦敦 |
| `city\|london\|label:LHR` | Heathrow | 希思罗机场 |
| `landmark\|elizabeth-tower` | Elizabeth Tower | 伊丽莎白塔 |
| `landmark\|tower-bridge` | Tower Bridge | 伦敦塔桥 |
| `landmark\|london-eye` | London Eye | 伦敦眼 |
| `city\|dubai\|name` | Dubai | 迪拜 |
| `city\|dubai\|place` | Dubai, United Arab Emirates | 阿拉伯联合酋长国迪拜 |
| `city\|dubai\|label:DXB` | Dubai Intl | 迪拜国际机场 |
| `landmark\|burj-khalifa` | Burj Khalifa | 哈利法塔 |
| `landmark\|museum-of-the-future` | Museum of the Future | 未来博物馆 |
| `city\|tokyo\|name` | Tokyo | 东京 |
| `city\|tokyo\|place` | Tokyo, Japan | 日本东京 |
| `city\|tokyo\|label:HND` | Haneda | 羽田机场 |
| `landmark\|tokyo-tower` | Tokyo Tower | 东京塔 |
| `landmark\|tokyo-skytree` | Tokyo Skytree | 东京晴空塔 |
| `landmark\|sensoji-hondo` | Sensoji Hondo | 浅草寺本堂 |
| `city\|kuala-lumpur\|name` | Kuala Lumpur | 吉隆坡 |
| `city\|kuala-lumpur\|place` | Kuala Lumpur, Malaysia | 马来西亚吉隆坡 |
| `city\|kuala-lumpur\|label:KUL` | Kuala Lumpur Intl | 吉隆坡国际机场 |
| `landmark\|batu-caves` | Batu Caves | 黑风洞 |
| `landmark\|merdeka-118` | Merdeka 118 | 默迪卡 118 大楼 |
| `city\|istanbul\|name` | Istanbul | 伊斯坦布尔 |
| `city\|istanbul\|place` | Istanbul, Türkiye | 土耳其伊斯坦布尔 |
| `city\|istanbul\|label:IST` | Istanbul | 伊斯坦布尔机场 |
| `landmark\|hagia-sophia` | Hagia Sophia | 圣索菲亚大教堂 |
| `landmark\|blue-mosque` | Blue Mosque | 蓝色清真寺 |
| `landmark\|galata-tower` | Galata Tower | 加拉塔塔 |
| `city\|singapore\|name` | Singapore | 新加坡 |
| `city\|singapore\|place` | Singapore | 新加坡 |
| `city\|singapore\|label:SIN` | Changi | 樟宜机场 |
| `landmark\|marina-bay-sands` | Marina Bay Sands | 滨海湾金沙酒店 |
| `landmark\|gardens-by-the-bay` | Gardens by the Bay | 滨海湾花园 |
| `city\|chicago\|name` | Chicago | 芝加哥 |
| `city\|chicago\|place` | Chicago, Illinois, USA | 美国伊利诺伊州芝加哥 |
| `city\|chicago\|label:ORD` | O'Hare | 奥黑尔机场 |
| `landmark\|willis-tower` | Willis Tower | 威利斯大厦 |
| `landmark\|buckingham-fountain` | Buckingham Fountain | 白金汉喷泉 |
| `city\|beijing\|name` | Beijing | 北京 |
| `city\|beijing\|place` | Beijing, China | 中国北京 |
| `city\|beijing\|label:PEK` | Capital | 首都机场 |
| `landmark\|temple-of-heaven` | Temple of Heaven | 天坛 |
| `landmark\|forbidden-city` | Forbidden City | 故宫 |
| `landmark\|great-wall` | Great Wall | 长城 |
| `city\|amsterdam\|name` | Amsterdam | 阿姆斯特丹 |
| `city\|amsterdam\|place` | Amsterdam, Netherlands | 荷兰阿姆斯特丹 |
| `landmark\|rijksmuseum` | Rijksmuseum | 荷兰国家博物馆 |
| `landmark\|anne-frank-house` | Anne Frank House | 安妮之家 |
| `city\|atlanta\|name` | Atlanta | 亚特兰大 |
| `city\|atlanta\|place` | Atlanta, Georgia, USA | 美国佐治亚州亚特兰大 |
| `city\|atlanta\|label:ATL` | Hartsfield–Jackson | 哈茨菲尔德–杰克逊机场 |
| `landmark\|georgia-state-capitol` | Georgia State Capitol | 佐治亚州议会大厦 |
| `landmark\|mercedes-benz-stadium` | Mercedes-Benz Stadium | 梅赛德斯-奔驰体育场 |
| `landmark\|fox-theatre` | Fox Theatre | 福克斯剧院 |
| `city\|dallas-fort-worth\|name` | Dallas–Fort Worth | 达拉斯–沃思堡 |
| `city\|dallas-fort-worth\|place` | Dallas–Fort Worth, Texas, USA | 美国得克萨斯州达拉斯–沃思堡 |
| `city\|dallas-fort-worth\|label:DFW` | Dallas/Fort Worth Intl | 达拉斯–沃思堡国际机场 |
| `landmark\|sixth-floor-museum` | Sixth Floor Museum | 六楼博物馆 |
| `city\|delhi\|name` | Delhi | 德里 |
| `city\|delhi\|place` | Delhi, India | 印度德里 |
| `city\|delhi\|label:DEL` | Indira Gandhi Intl | 英迪拉·甘地国际机场 |
| `landmark\|india-gate` | India Gate | 印度门 |
| `landmark\|qutub-minar` | Qutub Minar | 顾特卜塔 |
| `city\|denver\|name` | Denver | 丹佛 |
| `city\|denver\|place` | Denver, Colorado, USA | 美国科罗拉多州丹佛 |
| `city\|denver\|label:DEN` | Denver Intl | 丹佛国际机场 |
| `landmark\|colorado-state-capitol` | Colorado State Capitol | 科罗拉多州议会大厦 |
| `landmark\|red-rocks-amphitheatre` | Red Rocks Amphitheatre | 红石露天剧场 |
| `city\|guangzhou\|name` | Guangzhou | 广州 |
| `city\|guangzhou\|place` | Guangzhou, China | 中国广州 |
| `city\|guangzhou\|label:CAN` | Baiyun | 白云机场 |
| `landmark\|canton-tower` | Canton Tower | 广州塔 |
| `landmark\|chen-clan-ancestral-hall` | Chen Clan Ancestral Hall | 陈家祠 |
| `city\|madrid\|name` | Madrid | 马德里 |
| `city\|madrid\|place` | Madrid, Spain | 西班牙马德里 |
| `city\|madrid\|label:MAD` | Barajas | 巴拉哈斯机场 |
| `landmark\|royal-palace-of-madrid` | Royal Palace of Madrid | 马德里王宫 |
| `landmark\|puerta-de-alcala` | Puerta de Alcalá | 阿尔卡拉门 |
| `landmark\|cibeles-fountain` | Cibeles Fountain | 西贝莱斯喷泉 |
| `city\|seoul\|name` | Seoul | 首尔 |
| `city\|seoul\|place` | Seoul, South Korea | 韩国首尔 |
| `city\|seoul\|label:ICN` | Incheon | 仁川机场 |
| `landmark\|gwanghwamun` | Gwanghwamun | 光化门 |
| `landmark\|n-seoul-tower` | N Seoul Tower | N 首尔塔 |
| `landmark\|lotte-world-tower` | Lotte World Tower | 乐天世界大厦 |
| `city\|shanghai\|name` | Shanghai | 上海 |
| `city\|shanghai\|place` | Shanghai, China | 中国上海 |
| `city\|shanghai\|label:PVG` | Pudong | 浦东机场 |
| `city\|shanghai\|label:SHA` | Hongqiao | 虹桥机场 |
| `landmark\|the-bund` | The Bund | 外滩 |
| `landmark\|oriental-pearl-tower` | Oriental Pearl Tower | 东方明珠塔 |
| `landmark\|shanghai-tower` | Shanghai Tower | 上海中心大厦 |
| `city\|shenzhen\|name` | Shenzhen | 深圳 |
| `city\|shenzhen\|place` | Shenzhen, China | 中国深圳 |
| `city\|shenzhen\|label:SZX` | Bao'an | 宝安机场 |
| `landmark\|ping-an-finance-centre` | Ping An Finance Centre | 平安金融中心 |
| `landmark\|window-of-the-world` | Window of the World | 世界之窗 |
| `fact\|space-needle` | Built for the 1962 World's Fair · 184 m tall | 为 1962 年世博会而建 · 高 184 米 |
| `fact\|tijuana-arch` | Raised on Avenida Revolución for the year 2000 | 为迎接 2000 年而建于革命大道 |
| `fact\|griffith-observatory` | Opened in 1935 on Mount Hollywood | 1935 年开放，坐落在好莱坞山上 |
| `fact\|walt-disney-concert-hall` | Frank Gehry's steel-clad hall, opened in 2003 | 弗兰克·盖里设计的不锈钢外墙音乐厅，2003 年启用 |
| `fact\|eiffel-tower` | Built for the 1889 World's Fair · 330 m tall | 为 1889 年世博会而建 · 高 330 米 |
| `fact\|arc-de-triomphe` | Ordered by Napoleon in 1806 · 50 m tall | 拿破仑于 1806 年下令修建 · 高 50 米 |
| `fact\|notre-dame` | Gothic cathedral begun in 1163, reopened in 2024 | 1163 年始建的哥特式大教堂，2024 年重新开放 |
| `fact\|elizabeth-tower` | Home of Big Ben since 1859 · 96 m tall | 大本钟自 1859 年起悬挂于此 · 高 96 米 |
| `fact\|tower-bridge` | Victorian bascule bridge over the Thames, 1894 | 横跨泰晤士河的维多利亚式开合桥，1894 年建成 |
| `fact\|london-eye` | Opened for the millennium in 2000 · 135 m tall | 为迎接千禧年于 2000 年开放 · 高 135 米 |
| `fact\|burj-khalifa` | The world's tallest building since 2010 · 828 m | 自 2010 年起为世界最高建筑 · 828 米 |
| `fact\|burj-al-arab` | Sail-shaped hotel on its own island, opened in 1999 | 独占一座人工岛的帆船造型酒店，1999 年开业 |
| `fact\|museum-of-the-future` | A torus wrapped in Arabic calligraphy, 2022 | 外覆阿拉伯书法的环形建筑，2022 年开馆 |
| `fact\|tokyo-tower` | Opened in 1958 · 333 m tall | 1958 年开放 · 高 333 米 |
| `fact\|tokyo-skytree` | Japan's tallest structure, opened in 2012 · 634 m | 日本最高的建筑物，2012 年开放 · 634 米 |
| `fact\|sensoji-hondo` | Main hall of Sensō-ji, Tokyo's oldest temple | 东京最古老寺院浅草寺的正殿 |
| `fact\|petronas-towers` | The world's tallest buildings in 1998–2004 · 452 m | 1998 至 2004 年间的世界最高建筑 · 452 米 |
| `fact\|batu-caves` | Limestone temple caves guarded by a 43 m statue | 由 43 米高神像守护的石灰岩洞穴神庙 |
| `fact\|merdeka-118` | The world's second-tallest building · 679 m | 世界第二高楼 · 679 米 |
| `fact\|hagia-sophia` | Built as a cathedral in 537 under Justinian | 537 年查士丁尼在位时作为大教堂建成 |
| `fact\|blue-mosque` | The Sultan Ahmed Mosque, finished in 1616 | 即苏丹艾哈迈德清真寺，1616 年完工 |
| `fact\|galata-tower` | Genoese stone tower over the Golden Horn, 1348 | 俯瞰金角湾的热那亚石塔，1348 年建成 |
| `fact\|marina-bay-sands` | Three towers under one SkyPark, opened in 2010 | 三座塔楼共顶一座空中花园，2010 年开业 |
| `fact\|gardens-by-the-bay` | Supertrees of vertical gardens, opened in 2012 | 由垂直花园构成的擎天大树，2012 年开放 |
| `fact\|willis-tower` | The world's tallest building in 1973–1998 · 442 m | 1973 至 1998 年间的世界最高建筑 · 442 米 |
| `fact\|buckingham-fountain` | One of the world's largest fountains, since 1927 | 世界最大的喷泉之一，1927 年建成 |
| `fact\|temple-of-heaven` | Where Ming emperors prayed for harvests, from 1420 | 明朝皇帝祈求五谷丰登之处，1420 年建成 |
| `fact\|forbidden-city` | Palace of the Ming and Qing emperors, from 1420 | 明清两代的皇宫，1420 年建成 |
| `fact\|great-wall` | Walls built over two millennia across northern China | 历经两千多年修筑，横贯中国北方 |
| `fact\|rijksmuseum` | The Dutch national museum, home of The Night Watch | 荷兰的国家博物馆，珍藏名画《夜巡》 |
| `fact\|canal-ring` | Amsterdam's 17th-century canal ring, a World Heritage site | 阿姆斯特丹 17 世纪的运河环带，世界文化遗产 |
| `fact\|anne-frank-house` | Where Anne Frank hid from 1942 to 1944 | 安妮·弗兰克 1942 至 1944 年的藏身之处 |
| `fact\|georgia-state-capitol` | Gold-domed capitol, completed in 1889 | 金色圆顶的州议会大厦，1889 年落成 |
| `fact\|mercedes-benz-stadium` | Opened in 2017 under a pinwheel retractable roof | 2017 年启用，顶部是风车状的开合屋顶 |
| `fact\|fox-theatre` | Moorish-style movie palace, opened in 1929 | 摩尔风格的豪华电影院，1929 年开业 |
| `fact\|reunion-tower` | Dallas's lit-up ball tower, opened in 1978 · 171 m | 达拉斯的发光球顶塔，1978 年开放 · 171 米 |
| `fact\|sixth-floor-museum` | On the life, death and legacy of John F. Kennedy | 讲述约翰·F·肯尼迪的生平、遇刺与遗产 |
| `fact\|fort-worth-stockyards` | Historic cattle market with twice-daily cattle drives | 历史悠久的牲畜市场，每天两场赶牛巡游 |
| `fact\|india-gate` | War memorial arch completed in 1931 · 42 m tall | 1931 年落成的战争纪念拱门 · 高 42 米 |
| `fact\|qutub-minar` | Brick minaret begun around 1200 · 73 m tall | 约 1200 年始建的砖砌宣礼塔 · 高 73 米 |
| `fact\|lotus-temple` | Bahá'í house of worship shaped like a lotus, 1986 | 形似莲花的巴哈伊教礼拜堂，1986 年落成 |
| `fact\|colorado-state-capitol` | Gold-domed capitol with a step one mile high | 金色圆顶的州议会大厦，有一级台阶恰好海拔一英里 |
| `fact\|red-rocks-amphitheatre` | Open-air concert venue between red sandstone rocks | 红色砂岩巨石之间的露天音乐会场 |
| `fact\|canton-tower` | Twisting TV tower, opened in 2010 · 600 m tall | 扭转造型的电视塔，2010 年开放 · 高 600 米 |
| `fact\|chen-clan-ancestral-hall` | Carved clan academy completed in 1894 | 雕饰精美的宗族书院，1894 年落成 |
| `fact\|royal-palace-of-madrid` | Spain's official royal residence, finished in 1755 | 西班牙王室的官方宅邸，1755 年完工 |
| `fact\|puerta-de-alcala` | Neoclassical gate built for Charles III in 1778 | 1778 年为卡洛斯三世修建的新古典主义城门 |
| `fact\|cibeles-fountain` | The goddess Cybele's chariot fountain, from 1782 | 西贝莱斯女神驾车的喷泉，1782 年落成 |
| `fact\|gwanghwamun` | Main gate of Gyeongbokgung Palace, first built in 1395 | 景福宫正门，始建于 1395 年 |
| `fact\|n-seoul-tower` | Tower on top of Namsan Mountain · 236 m tall | 矗立在南山之巅的高塔 · 高 236 米 |
| `fact\|lotte-world-tower` | Korea's tallest building, opened in 2017 · 555 m | 韩国最高建筑，2017 年开放 · 555 米 |
| `fact\|the-bund` | Shanghai's riverfront of colonial-era buildings | 上海黄浦江畔的万国建筑博览群 |
| `fact\|oriental-pearl-tower` | TV tower of pink spheres, opened in 1994 · 468 m | 由粉色球体串起的电视塔，1994 年开放 · 468 米 |
| `fact\|shanghai-tower` | China's tallest building, finished in 2015 · 632 m | 中国最高建筑，2015 年建成 · 632 米 |
| `fact\|ping-an-finance-centre` | Shenzhen's tallest tower, finished in 2017 · 599 m | 深圳最高楼，2017 年建成 · 599 米 |
| `fact\|window-of-the-world` | Theme park of world landmarks in miniature, 1994 | 汇集世界名胜微缩景观的主题公园，1994 年开园 |

## Chupi's ideas (2990, 184 flagged)

| Key | English | Chinese |
| --- | --- | --- |
| `area\|seattle\|Magnolia` | Magnolia | ⚑ Magnolia: translated as 木兰 (magnolia); no settled Chinese name found<br>木兰区 |
| `area\|tijuana\|Zona Río` | Zona Río | ⚑ Zona Río: translated (river zone); Chinese sources vary<br>河畔区 |
| `area\|london\|Tower Hill` | Tower Hill | ⚑ Tower Hill: 塔丘 as on Chinese Tube maps; some sources write 塔山<br>塔丘 |
| `area\|london\|Kew` | Kew | ⚑ Kew: named after 邱园 (Kew Gardens); the district itself has no common Chinese name<br>邱园 |
| `area\|dubai\|Deira` | Deira | ⚑ Deira: 德拉 as Chinese travel guides write it; some sources write 德伊勒<br>德拉 |
| `area\|tokyo\|Komagome` | Komagome | ⚑ Komagome: written 驹込 in Japanese, but 込 isn't in GB2312; 驹入 is a reviewer's call<br>驹入 |
| `area\|kuala-lumpur\|Robson Heights` | Robson Heights | ⚑ Robson Heights: translated and transliterated; no settled Chinese name found<br>罗布森高地 |
| `area\|chicago\|Wrigleyville` | Wrigleyville | ⚑ Wrigleyville: transliterated after 瑞格利球场 (Wrigley Field)<br>瑞格利维尔 |
| `area\|amsterdam\|Leidseplein` | Leidseplein | ⚑ Leidseplein: 莱兹广场; some guides write 莱顿广场<br>莱兹广场 |
| `area\|atlanta\|Little Five Points` | Little Five Points | ⚑ Little Five Points: translated; no settled Chinese name found<br>小五点区 |
| `area\|dallas-fort-worth\|Deep Ellum` | Deep Ellum | ⚑ Deep Ellum: transliterated<br>深埃勒姆 |
| `area\|delhi\|INA` | INA | ⚑ INA: the code stays in Latin (the Dilli Haat INA area, named after its market)<br>INA 区 |
| `area\|delhi\|Kalkaji` | Kalkaji | ⚑ Kalkaji: transliterated<br>卡尔卡吉 |
| `area\|denver\|RiNo` | RiNo | ⚑ RiNo (River North Art District): transliterated as 里诺<br>里诺艺术区 |
| `area\|denver\|Cheesman Park` | Cheesman Park | ⚑ Cheesman Park: transliterated<br>奇斯曼公园 |
| `area\|madrid\|La Latina` | La Latina | ⚑ La Latina: transliterated; Chinese guides vary (拉蒂纳, 拉丁区)<br>拉蒂纳区 |
| `area\|seoul\|DMZ` | DMZ | ⚑ DMZ: the code stays in Latin beside 非军事区, as Chinese tour listings write it<br>DMZ 非军事区 |
| `area\|vancouver\|Kitsilano` | Kitsilano | ⚑ Kitsilano: the local Chinese name 基斯兰奴; also seen as 基茨兰诺<br>基斯兰奴 |
| `area\|vancouver\|UBC` | UBC | ⚑ the check needs the code UBC (University of British Columbia, 不列颠哥伦比亚大学)<br>UBC 校园 |
| `area\|cape-town\|City Bowl` | City Bowl | ⚑ City Bowl rendered literally; no established Chinese name<br>城市碗区 |
| `area\|cape-town\|V&A Waterfront` | V&A Waterfront | ⚑ V&A kept in Latin, as Chinese guides write it (in full 维多利亚和阿尔弗雷德码头)<br>V&A 海滨区 |
| `area\|salt-lake-city\|Capitol Hill` | Capitol Hill | ⚑ Capitol Hill: 议会山, to match 州议会大厦 (Washington's is 国会山)<br>议会山 |
| `area\|salt-lake-city\|East Bench` | East Bench | ⚑ East Bench translated (a foothill terrace); no established Chinese name<br>东台地 |
| `area\|salt-lake-city\|Sugar House` | Sugar House | ⚑ Sugar House translated; no established Chinese name<br>糖屋区 |
| `area\|salt-lake-city\|Cottonwood Canyons` | Cottonwood Canyons | ⚑ Cottonwood Canyons: Chinese ski sites vary (棉木/棉白杨)<br>棉木峡谷 |
| `area\|zurich\|Uetliberg` | Uetliberg | ⚑ Uetliberg: Chinese sources vary (于特利山/玉特利山)<br>于特利山 |
| `area\|zurich\|Flumserberg` | Flumserberg | ⚑ Flumserberg transliterated<br>弗卢姆瑟山 |
| `area\|lima\|Pueblo Libre` | Pueblo Libre | ⚑ Pueblo Libre transliterated<br>普韦布洛利夫雷 |
| `area\|kyoto-osaka\|Minami` | Minami | ⚑ Minami: Osaka's south side (Namba, Shinsaibashi), also called 难波<br>大阪南区 |
| `area\|new-orleans\|Tremé` | Tremé | ⚑ Tremé transliterated<br>特雷梅 |
| `area\|rome\|Trastevere` | Trastevere | ⚑ Trastevere: travel writing's 特拉斯提弗列 (Xinhua would be 特拉斯泰韦雷)<br>特拉斯提弗列 |
| `area\|athens\|Exarchia` | Exarchia | ⚑ Exarchia transliterated<br>埃克萨基亚 |
| `area\|vienna\|Landstraße` | Landstraße | ⚑ Landstraße transliterated (Vienna's 3rd district)<br>兰德施特拉塞 |
| `area\|vienna\|Naschmarkt` | Naschmarkt | ⚑ Naschmarkt: Chinese sources vary (纳旭/纳什市场)<br>纳旭市场 |
| `area\|san-francisco\|Lands End` | Lands End | ⚑ Lands End as 天涯海角, as some Chinese guides call it; others keep the English<br>天涯海角 |
| `area\|buenos-aires\|Microcentro` | Microcentro | ⚑ Microcentro (the downtown core) translated as 中心区<br>中心区 |
| `idea\|seattle\|Cafés along Winslow Way\|title` | Cafés along Winslow Way | ⚑ Winslow Way: transliterated<br>温斯洛路沿街的咖啡馆 |
| `idea\|tijuana\|Day trip to Rosarito Beach\|note` | Puerto Nuevo's lobster just south | ⚑ Puerto Nuevo: translated as 新港镇 (new port)<br>再往南不远是新港镇的龙虾 |
| `idea\|tijuana\|Pasaje Rodríguez's murals and small galleries\|title` | Pasaje Rodríguez's murals and small galleries | ⚑ Pasaje Rodríguez: transliterated<br>罗德里格斯巷的壁画和小画廊 |
| `idea\|tijuana\|Craft beer tasting in Plaza Fiesta\|title` | Craft beer tasting in Plaza Fiesta | ⚑ Plaza Fiesta: transliterated<br>在菲耶斯塔广场品尝精酿啤酒 |
| `idea\|tijuana\|Chilaquiles at a fonda\|title` | Chilaquiles at a fonda | ⚑ Chilaquiles: described (玉米片 in chili salsa), no settled Chinese name<br>家常小馆的辣酱玉米片 |
| `idea\|tijuana\|Food trucks at Telefónica Gastro Park\|title` | Food trucks at Telefónica Gastro Park | ⚑ Telefónica Gastro Park: transliterated<br>特莱福尼卡美食园的餐车 |
| `idea\|los-angeles\|Pancakes at a classic Googie coffee shop\|title` | Pancakes at a classic Googie coffee shop | ⚑ Googie (architecture style): transliterated as 古奇<br>经典古奇风格咖啡馆的松饼 |
| `idea\|los-angeles\|Martinis and steaks at an old Hollywood grill\|note` | Musso & Frank, open since 1919 | ⚑ Musso & Frank: transliterated<br>穆索与弗兰克扒房，1919 年开业 |
| `idea\|paris\|Cafés and market stalls on Rue Cler\|title` | Cafés and market stalls on Rue Cler | ⚑ Rue Cler: transliterated<br>克莱尔街的咖啡馆和市集摊位 |
| `idea\|dubai\|Souk Madinat Jumeirah by night\|title` | Souk Madinat Jumeirah by night | ⚑ Madinat Jumeirah: 卓美亚古城, the resort's Chinese brand name (the district is 朱美拉)<br>夜游卓美亚古城市集 |
| `idea\|tokyo\|Thick toast and coffee at a kissaten\|title` | Thick toast and coffee at a kissaten | ⚑ kissaten: 吃茶店 (Japanese 喫茶店; 喫 isn't in GB2312)<br>老派吃茶店的厚切吐司和咖啡 |
| `idea\|kuala-lumpur\|Bars along Changkat Bukit Bintang\|title` | Bars along Changkat Bukit Bintang | ⚑ Changkat Bukit Bintang: changkat (small hill) translated as 坡<br>武吉免登坡的酒吧街 |
| `idea\|istanbul\|Day trip to the Princes' Islands\|note` | Car-free Büyükada by ferry | ⚑ Büyükada: transliterated (the name means 大岛, big island)<br>乘渡轮去无车的比于克阿达岛 |
| `idea\|singapore\|Hawker stalls at Satay by the Bay\|title` | Hawker stalls at Satay by the Bay | ⚑ Satay by the Bay: 沙爹坊 translated; the official Chinese name wasn't checked<br>滨海湾沙爹坊的小贩摊 |
| `idea\|chicago\|Blues or jazz at a club\|note` | Halsted Street's blues bars | ⚑ Halsted Street: transliterated<br>霍尔斯特德街的蓝调酒吧 |
| `idea\|chicago\|Pączki from a Polish bakery\|title` | Pączki from a Polish bakery | ⚑ Pączki: transliterated as 庞奇基<br>波兰面包店的庞奇基甜甜圈 |
| `idea\|amsterdam\|De Hallen's shops and the Ten Katemarkt\|title` | De Hallen's shops and the Ten Katemarkt | ⚑ De Hallen and Ten Katemarkt: transliterated<br>德哈伦的商店和滕卡特市场 |
| `idea\|amsterdam\|NDSM wharf by free ferry\|title` | NDSM wharf by free ferry | ⚑ NDSM: kept in Latin, as Chinese guides write it<br>乘免费渡轮去 NDSM 码头 |
| `idea\|amsterdam\|Live music at Paradiso or Melkweg\|title` | Live music at Paradiso or Melkweg | ⚑ Paradiso and Melkweg: translated (paradise, Milky Way)<br>天堂音乐厅或银河音乐厅的现场音乐 |
| `idea\|amsterdam\|Jazz at the Bimhuis\|title` | Jazz at the Bimhuis | ⚑ Bimhuis: transliterated and translated (huis = house)<br>比姆之家的爵士乐 |
| `idea\|amsterdam\|Jazz at the Bimhuis\|note` | On the IJ waterfront | ⚑ IJ: 艾河; Chinese guides often write IJ 河<br>位于艾河河畔 |
| `idea\|amsterdam\|Dim sum on the Zeedijk\|title` | Dim sum on the Zeedijk | ⚑ Zeedijk: transliterated (the name means sea dyke)<br>泽代克街的点心 |
| `idea\|atlanta\|Morning walk on the BeltLine Eastside Trail\|title` | Morning walk on the BeltLine Eastside Trail | ⚑ BeltLine: translated as 环城绿道 (a belt of trails); no settled Chinese name found<br>清晨漫步环城绿道东段 |
| `idea\|atlanta\|Chili dogs at The Varsity\|title` | Chili dogs at The Varsity | ⚑ The Varsity: transliterated<br>瓦西提的辣酱热狗 |
| `idea\|dallas-fort-worth\|Two-stepping at Billy Bob's Texas\|title` | Two-stepping at Billy Bob's Texas | ⚑ Billy Bob's Texas: transliterated<br>在比利·鲍勃得州酒吧跳两步舞 |
| `idea\|dallas-fort-worth\|Kolaches from a Czech bakery\|title` | Kolaches from a Czech bakery | ⚑ Kolache: transliterated as 科拉奇<br>捷克面包店的科拉奇甜面包 |
| `idea\|delhi\|The National Museum on Janpath\|title` | The National Museum on Janpath | ⚑ Janpath: transliterated (the name means people's path)<br>詹帕特路的印度国家博物馆 |
| `idea\|delhi\|India Gate and Kartavya Path\|title` | India Gate and Kartavya Path | ⚑ Kartavya Path: translated (duty path); Chinese media vary<br>印度门和职责之路 |
| `idea\|delhi\|Dilli Haat's crafts and food\|title` | Dilli Haat's crafts and food | ⚑ Dilli Haat: transliterated<br>德里哈特集市的手工艺品和美食 |
| `idea\|delhi\|Coffee and pastries at Khan Market\|title` | Coffee and pastries at Khan Market | ⚑ Khan Market: transliterated<br>汗市场的咖啡和糕点 |
| `idea\|delhi\|Mutton korma and kebabs at Karim's\|title` | Mutton korma and kebabs at Karim's | ⚑ Karim's: transliterated<br>卡里姆老店的科尔马炖羊肉和烤串 |
| `idea\|madrid\|Churros and chocolate at San Ginés\|title` | Churros and chocolate at San Ginés | ⚑ San Ginés: transliterated<br>圣希内斯的吉事果和热巧克力 |
| `idea\|madrid\|Roast suckling pig at Botín\|title` | Roast suckling pig at Botín | ⚑ Botín: transliterated<br>波丁餐厅的烤乳猪 |
| `idea\|madrid\|The taverns of Calle Cava Baja\|title` | The taverns of Calle Cava Baja | ⚑ Calle Cava Baja: transliterated<br>卡瓦巴哈街的小酒馆 |
| `idea\|shanghai\|Scallion oil noodles at a noodle shop\|note` | Cong you ban mian | ⚑ the English note is the dish's pinyin, so it gives the full Chinese name<br>地道叫法：葱油拌面 |
| `idea\|shenzhen\|OCT Loft's galleries and cafés\|title` | OCT Loft's galleries and cafés | ⚑ OCT Loft kept as the brand (signs write OCT-LOFT, 华侨城创意文化园); the check needs the code OCT; same for the two other OCT Loft entries<br>OCT Loft 华侨城创意园的画廊和咖啡馆 |
| `idea\|cancun\|Swim with whale sharks\|note` | From Holbox or Isla Mujeres | ⚑ Holbox transliterated as English reads it; Spanish gives 奥尔博克斯岛<br>从霍尔博克斯岛或女人岛出发 |
| `idea\|cancun\|Huevos motuleños at a Yucatecan café\|title` | Huevos motuleños at a Yucatecan café | ⚑ huevos motuleños (Motul-style eggs) have no established Chinese name<br>尤卡坦小馆的莫图尔式煎蛋 |
| `idea\|cancun\|Tikin xic grilled fish on Isla Mujeres\|title` | Tikin xic grilled fish on Isla Mujeres | ⚑ tikin xic, described as Maya grilled fish<br>女人岛的玛雅烤鱼 |
| `idea\|cancun\|Panuchos and salbutes at a cenaduría\|title` | Panuchos and salbutes at a cenaduría | ⚑ panuchos and salbutes, two Yucatecan fried tortillas, described rather than transliterated<br>小馆里的尤卡坦炸玉米饼 |
| `idea\|los-cabos\|Camel or ATV ride on the desert coast\|title` | Camel or ATV ride on the desert coast | ⚑ the check needs the code ATV; 沙滩车 says what it is<br>在沙漠海岸骑骆驼或开 ATV 沙滩车 |
| `idea\|puerto-vallarta\|Las Caletas or Majahuitas beaches by boat\|title` | Las Caletas or Majahuitas beaches by boat | ⚑ Las Caletas and Majahuitas transliterated<br>乘船去拉斯卡莱塔斯或马哈维塔斯海滩 |
| `idea\|puerto-vallarta\|Bars and live music on Calle Olas Altas\|title` | Bars and live music on Calle Olas Altas | ⚑ Calle Olas Altas transliterated<br>奥拉斯阿尔塔斯街的酒吧和现场音乐 |
| `idea\|honolulu\|Pearl Harbor and the USS Arizona Memorial\|title` | Pearl Harbor and the USS Arizona Memorial | ⚑ the check needs the code USS; usually written 亚利桑那号战舰纪念馆<br>珍珠港和 USS 亚利桑那号纪念馆 |
| `idea\|honolulu\|Bishop Museum\|title` | Bishop Museum | ⚑ Bishop Museum: Xinhua's 毕晓普; also seen as 毕夏普博物馆<br>毕晓普博物馆 |
| `idea\|honolulu\|Loco moco at a local diner\|title` | Loco moco at a local diner | ⚑ loco moco transliterated (also called 夏威夷汉堡排饭)<br>本地小馆的洛可摩可饭 |
| `idea\|honolulu\|Spam musubi from a corner store\|title` | Spam musubi from a corner store | ⚑ the usual name 午餐肉饭团 holds the meal word 午餐, so the brand Spam stays in Latin<br>街角小店的 Spam 饭团 |
| `idea\|rio-de-janeiro\|Sunrise at Arpoador rock\|title` | Sunrise at Arpoador rock | ⚑ Arpoador transliterated<br>阿尔波阿多尔礁石看日出 |
| `idea\|rio-de-janeiro\|Parque Lage's mansion and gardens\|title` | Parque Lage's mansion and gardens | ⚑ Parque Lage transliterated (Portuguese Lage); also seen as 拉吉公园<br>拉热公园的宅邸和花园 |
| `idea\|sydney\|The Gap's cliff walk at Watsons Bay\|title` | The Gap's cliff walk at Watsons Bay | ⚑ The Gap rendered 峡口; no established Chinese name<br>屈臣氏湾的峡口悬崖步道 |
| `idea\|sydney\|Bircher muesli and a flat white\|title` | Bircher muesli and a flat white | ⚑ Bircher muesli transliterated (隔夜燕麦 is the closest common term)<br>比尔歇燕麦和一杯澳白 |
| `idea\|barcelona\|Churros and thick hot chocolate on Carrer de Petritxol\|title` | Churros and thick hot chocolate on Carrer de Petritxol | ⚑ Carrer de Petritxol transliterated<br>佩特里措尔街的吉事果和浓热巧克力 |
| `idea\|lisbon\|A galão and a tosta mista at a pastelaria\|title` | A galão and a tosta mista at a pastelaria | ⚑ galão transliterated 加朗 (a milky coffee)<br>糕饼店的加朗咖啡和火腿奶酪吐司 |
| `idea\|vancouver\|Craft beer in Brewery Creek\|title` | Craft beer in Brewery Creek | ⚑ Brewery Creek translated literally<br>啤酒溪的精酿啤酒 |
| `idea\|reykjavik\|A hot dog from Bæjarins Beztu Pylsur\|title` | A hot dog from Bæjarins Beztu Pylsur | ⚑ the stand Bæjarins Beztu Pylsur, given by its meaning, "the town's best hot dogs"<br>“城里最好吃的热狗”摊的热狗 |
| `idea\|queenstown\|Lake cruise on the TSS Earnslaw\|title` | Lake cruise on the TSS Earnslaw | ⚑ the check needs the code TSS; the ship is usually 厄恩斯劳号<br>乘 TSS 厄恩斯劳号蒸汽船游湖 |
| `idea\|cusco\|Andean folk dances at the Centro Qosqo de Arte Nativo\|title` | Andean folk dances at the Centro Qosqo de Arte Nativo | ⚑ Centro Qosqo de Arte Nativo translated (科斯科 = Qosqo)<br>科斯科本土艺术中心的安第斯民间舞 |
| `idea\|cusco\|Tamales and api from a street vendor\|title` | Tamales and api from a street vendor | ⚑ api transliterated 阿皮; the note explains it<br>街头小贩的玉米粽和阿皮 |
| `idea\|cusco\|Chiriuchu, the Corpus Christi feast dish\|title` | Chiriuchu, the Corpus Christi feast dish | ⚑ chiriuchu described, not transliterated<br>基督圣体节的节庆冷盘 |
| `idea\|san-jose-costa-rica\|Gallo pinto with eggs and natilla\|title` | Gallo pinto with eggs and natilla | ⚑ gallo pinto (rice and beans) rendered literally as 花斑公鸡饭<br>花斑公鸡饭配鸡蛋和酸奶油 |
| `idea\|san-jose-costa-rica\|Chifrijo and a cold Imperial at a bar\|title` | Chifrijo and a cold Imperial at a bar | ⚑ chifrijo transliterated; Imperial is the beer brand, kept in Latin<br>酒吧的奇夫里霍配冰镇 Imperial 啤酒 |
| `idea\|nairobi\|Mandazi and chai at a local café\|title` | Mandazi and chai at a local café | ⚑ mandazi transliterated 曼达兹<br>本地小馆的曼达兹和香料奶茶 |
| `idea\|cape-town\|Bobotie at a Cape Malay restaurant in Bo-Kaap\|title` | Bobotie at a Cape Malay restaurant in Bo-Kaap | ⚑ bobotie transliterated 博博蒂; the note explains it<br>波卡普开普马来餐馆的博博蒂 |
| `idea\|salt-lake-city\|Ensign Peak sunrise hike\|title` | Ensign Peak sunrise hike | ⚑ Ensign Peak transliterated; no established Chinese name<br>恩赛因峰日出徒步 |
| `idea\|salt-lake-city\|Red Butte Garden\|title` | Red Butte Garden | ⚑ Red Butte translated; no established Chinese name<br>红丘植物园 |
| `idea\|salt-lake-city\|Cathedral of the Madeleine\|title` | Cathedral of the Madeleine | ⚑ transliterated; Chinese sources vary<br>玛德琳大教堂 |
| `idea\|salt-lake-city\|Great Salt Lake's shore at Saltair\|title` | Great Salt Lake's shore at Saltair | ⚑ Saltair transliterated<br>索尔泰尔一带的大盐湖湖岸 |
| `idea\|salt-lake-city\|Biscuits and gravy at a neighborhood diner\|title` | Biscuits and gravy at a neighborhood diner | ⚑ biscuits as 比司吉 (the American kind, close to a scone)<br>街坊小馆的比司吉配肉汁 |
| `idea\|salt-lake-city\|Kalua pork and rice at a Hawaiian grill\|title` | Kalua pork and rice at a Hawaiian grill | ⚑ Kalua transliterated as 卡鲁瓦<br>夏威夷烧烤店的卡鲁瓦猪肉饭 |
| `idea\|salt-lake-city\|An Italian sub at Caputo's by Pioneer Park\|title` | An Italian sub at Caputo's by Pioneer Park | ⚑ Caputo's transliterated as 卡普托熟食店<br>先锋公园旁卡普托熟食店的意式潜艇堡 |
| `idea\|salt-lake-city\|Mole at Red Iguana\|title` | Mole at Red Iguana | ⚑ Red Iguana translated as 红鬣蜥餐厅<br>红鬣蜥餐厅的莫莱酱 |
| `idea\|salt-lake-city\|Tacos al pastor at a taqueria\|title` | Tacos al pastor at a taqueria | ⚑ al pastor as 牧羊人烤肉 (literal "shepherd style"); Chinese menus vary<br>塔可店的牧羊人烤肉塔可 |
| `idea\|zurich\|Lake boat cruise\|note` | Boats leave from Bürkliplatz | ⚑ Bürkliplatz transliterated<br>游船从比尔克利广场出发 |
| `idea\|zurich\|Im Viadukt's railway-arch shops\|title` | Im Viadukt's railway-arch shops | ⚑ the name Im Viadukt left out; translated as what it is<br>铁路高架桥拱下的小店 |
| `idea\|zurich\|Gipfeli and a café crème at a bakery\|title` | Gipfeli and a café crème at a bakery | ⚑ Gipfeli transliterated; the note explains it<br>面包房的吉普费利和奶油咖啡 |
| `idea\|zurich\|Birchermüesli at a café\|title` | Birchermüesli at a café | ⚑ Birchermüesli transliterated as 比歇尔麦片<br>咖啡馆的比歇尔麦片 |
| `idea\|zurich\|Coffee and pastries at Sprüngli on Paradeplatz\|title` | Coffee and pastries at Sprüngli on Paradeplatz | ⚑ Sprüngli transliterated as 斯普林利<br>阅兵广场斯普林利的咖啡和糕点 |
| `idea\|zurich\|Coffee and pastries at Sprüngli on Paradeplatz\|note` | Try the Luxemburgerli | ⚑ Luxemburgerli rendered as what they are (mini macarons)<br>尝尝招牌迷你马卡龙 |
| `idea\|zurich\|Wurstsalat with cheese at a Beiz\|note` | Sausage salad; a Beiz is a pub | ⚑ Beiz transliterated as 拜茨; the title says 小酒馆<br>瑞士人管小酒馆叫“拜茨” |
| `idea\|zurich\|The vegetarian buffet at Hiltl, since 1898\|title` | The vegetarian buffet at Hiltl, since 1898 | ⚑ Hiltl transliterated as 希尔特尔<br>希尔特尔的素食自助，始于 1898 年 |
| `idea\|zurich\|Lucerne's Chügelipastete, a puff-pastry pie\|title` | Lucerne's Chügelipastete, a puff-pastry pie | ⚑ the name Chügelipastete left out; translated as what it is<br>卢塞恩酥皮肉馅饼 |
| `idea\|zurich\|Lake perch fillets with tartar sauce\|note` | Eglifilets on Swiss menus | ⚑ Eglifilets kept in Latin, as the menus write it<br>瑞士菜单上叫 Eglifilets |
| `idea\|zurich\|Swiss classics at Kronenhalle, among Chagalls\|title` | Swiss classics at Kronenhalle, among Chagalls | ⚑ Kronenhalle transliterated as 克罗嫩哈勒<br>克罗嫩哈勒的瑞士经典菜，与夏加尔真迹相伴 |
| `idea\|sapporo\|A morning set at a kissaten\|title` | A morning set at a kissaten | ⚑ kissaten is 喫茶店, but 喫 isn't in GB2312; wrote 吃茶店<br>吃茶店的早晨套餐 |
| `idea\|sapporo\|Zangi, Hokkaido's fried chicken, with rice\|title` | Zangi, Hokkaido's fried chicken, with rice | ⚑ Zangi transliterated as 赞吉<br>北海道炸鸡“赞吉”配米饭 |
| `idea\|lake-tahoe\|Vikingsholm and the Emerald Bay trail\|title` | Vikingsholm and the Emerald Bay trail | ⚑ Vikingsholm as 维京城堡, as Chinese travel blogs call it<br>维京城堡和翡翠湾步道 |
| `idea\|lake-tahoe\|Skiing at Palisades Tahoe\|title` | Skiing at Palisades Tahoe | ⚑ Palisades Tahoe transliterated<br>去帕利塞兹太浩滑雪 |
| `idea\|lake-tahoe\|Stateline's casinos and shows\|title` | Stateline's casinos and shows | ⚑ Stateline transliterated as 斯泰特莱恩<br>斯泰特莱恩的赌场和演出 |
| `idea\|mexico-city\|Chilaquiles at a fonda\|title` | Chilaquiles at a fonda | ⚑ Chilaquiles rendered as what they are (辣酱玉米片)<br>家常小馆的辣酱玉米片 |
| `idea\|mexico-city\|Tamales and atole from a street cart\|note` | Try a guajolota, a tamal in a roll | ⚑ guajolota transliterated as 瓜霍洛塔<br>试试“瓜霍洛塔”：面包夹玉米粽 |
| `idea\|mexico-city\|Churros and hot chocolate at El Moro\|title` | Churros and hot chocolate at El Moro | ⚑ El Moro transliterated as 埃尔莫罗<br>埃尔莫罗的吉拿棒和热巧克力 |
| `idea\|mexico-city\|Tacos al pastor at a street stand\|title` | Tacos al pastor at a street stand | ⚑ al pastor as 牧羊人烤肉 (literal "shepherd style"); Chinese menus vary<br>街头小摊的牧羊人烤肉塔可 |
| `idea\|mexico-city\|Tacos al pastor at a street stand\|note` | Ask for it con todo, with pineapple | ⚑ con todo kept in Latin: it's what you say when ordering ("with everything")<br>点单说 con todo，配菠萝 |
| `idea\|mexico-city\|Tuna tostadas at Contramar in Roma Norte\|title` | Tuna tostadas at Contramar in Roma Norte | ⚑ Contramar transliterated as 康特拉马尔<br>北罗马区康特拉马尔的金枪鱼脆饼 |
| `idea\|mexico-city\|Barbacoa and pulque by the pyramids\|title` | Barbacoa and pulque by the pyramids | ⚑ pulque as 普逵酒 (Chinese wiki's name)<br>金字塔旁的坑烤羊肉和普逵酒 |
| `idea\|mexico-city\|Pozole at a pozolería\|title` | Pozole at a pozolería | ⚑ pozole transliterated as 波索莱<br>波索莱专门店的玉米肉汤 |
| `idea\|lima\|Huaca Pucllana's adobe pyramid\|title` | Huaca Pucllana's adobe pyramid | ⚑ Huaca Pucllana transliterated; Chinese sources vary<br>普克利亚纳神庙的土砖金字塔 |
| `idea\|lima\|The Magic Water Circuit's fountains\|title` | The Magic Water Circuit's fountains | ⚑ Circuito Mágico del Agua: Chinese names vary<br>魔幻水公园的喷泉 |
| `idea\|lima\|Coffee and alfajores at a Miraflores café\|title` | Coffee and alfajores at a Miraflores café | ⚑ alfajores rendered as what they are (焦糖夹心饼)<br>米拉弗洛雷斯咖啡馆的咖啡和焦糖夹心饼 |
| `idea\|lima\|Pachamanca at a country restaurant near Pachacamac\|title` | Pachamanca at a country restaurant near Pachacamac | ⚑ Pachamanca transliterated as 帕查曼卡; the note explains it<br>帕查卡马克附近乡村餐馆的帕查曼卡 |
| `idea\|bangkok\|Grilled pork and sticky rice from a cart\|note` | Moo ping, a street favorite | ⚑ the Thai name moo ping left out<br>泰式烤猪肉串，街头人气小吃 |
| `idea\|bangkok\|Moo kratha, a Thai grill and hot pot\|title` | Moo kratha, a Thai grill and hot pot | ⚑ the name moo kratha left out; translated as what it is<br>泰式烤肉火锅 |
| `idea\|kyoto-osaka\|A morning set at a kissaten\|title` | A morning set at a kissaten | ⚑ kissaten is 喫茶店, but 喫 isn't in GB2312; wrote 吃茶店<br>吃茶店的早晨套餐 |
| `idea\|hong-kong\|Day trip to Macau\|note` | Bring your passport; about an hour away | ⚑ passport made 证件: visitors from the mainland use the 港澳通行证<br>带好证件，约一小时路程 |
| `idea\|new-orleans\|Sunrise on the riverfront Moonwalk\|title` | Sunrise on the riverfront Moonwalk | ⚑ Moonwalk translated as 月光步道<br>在河滨“月光步道”看日出 |
| `idea\|new-orleans\|Mardi Gras World\|title` | Mardi Gras World | ⚑ Mardi Gras World (the float workshop) translated<br>狂欢节世界 |
| `idea\|new-orleans\|Preservation Hall jazz\|title` | Preservation Hall jazz | ⚑ Preservation Hall translated as 保存厅; Chinese sources vary<br>保存厅的爵士乐 |
| `idea\|new-orleans\|Biscuits and grits at a neighborhood café\|title` | Biscuits and grits at a neighborhood café | ⚑ biscuits as 比司吉 (the American kind, close to a scone)<br>街坊咖啡馆的比司吉和玉米粥 |
| `idea\|new-orleans\|A muffuletta from a French Quarter deli\|title` | A muffuletta from a French Quarter deli | ⚑ muffuletta transliterated as 穆夫莱塔<br>法国区熟食店的穆夫莱塔三明治 |
| `idea\|new-orleans\|Fried chicken at Willie Mae's in Tremé\|title` | Fried chicken at Willie Mae's in Tremé | ⚑ Willie Mae's transliterated<br>特雷梅威利·梅家的炸鸡 |
| `idea\|new-orleans\|Turtle soup at Commander's Palace\|title` | Turtle soup at Commander's Palace | ⚑ Commander's Palace translated as 指挥官宫殿<br>指挥官宫殿的龟肉汤 |
| `idea\|rome\|Maritozzo with whipped cream at a pasticceria\|title` | Maritozzo with whipped cream at a pasticceria | ⚑ maritozzo transliterated; the note explains it<br>甜点店的马里托佐配鲜奶油 |
| `idea\|rome\|Coffee at Sant'Eustachio by the Pantheon\|title` | Coffee at Sant'Eustachio by the Pantheon | ⚑ Sant'Eustachio transliterated<br>万神殿旁圣欧斯塔基奥咖啡馆的咖啡 |
| `idea\|rome\|Amatriciana at a Roman trattoria\|title` | Amatriciana at a Roman trattoria | ⚑ Amatriciana transliterated<br>罗马小馆的阿马特里恰纳意面 |
| `idea\|athens\|Anafiotika's island-style lanes\|title` | Anafiotika's island-style lanes | ⚑ Anafiotika transliterated<br>阿纳菲奥蒂卡的海岛风小巷 |
| `idea\|athens\|Bougatsa, a filo pie\|title` | Bougatsa, a filo pie | ⚑ bougatsa transliterated as 布加查<br>希腊酥皮派布加查 |
| `idea\|cairo\|Tanoura dancers at the Wikala of al-Ghuri\|title` | Tanoura dancers at the Wikala of al-Ghuri | ⚑ Wikala of al-Ghuri as 古里商馆; tanoura as 苏菲旋转舞<br>古里商馆的苏菲旋转舞 |
| `idea\|cairo\|Mint tea at El Fishawy, Khan el-Khalili's old café\|title` | Mint tea at El Fishawy, Khan el-Khalili's old café | ⚑ El Fishawy transliterated as 菲沙维<br>汗哈利利老店菲沙维咖啡馆的薄荷茶 |
| `idea\|cairo\|Ful medames and taameya from a street cart\|title` | Ful medames and taameya from a street cart | ⚑ taameya transliterated as 塔米亚; the note explains it<br>街头小车的蚕豆泥和塔米亚 |
| `idea\|cairo\|Ful and falafel at Felfela, since 1959\|title` | Ful and falafel at Felfela, since 1959 | ⚑ Felfela transliterated as 费尔费拉<br>费尔费拉的蚕豆泥和炸豆丸，始于 1959 年 |
| `idea\|cairo\|Koshari at Abou Tarek\|title` | Koshari at Abou Tarek | ⚑ Abou Tarek transliterated<br>阿布·塔雷克的库沙里 |
| `idea\|cairo\|Stuffed pigeon near Al-Azhar\|note` | Hamam mahshi, an Egyptian classic | ⚑ the Arabic name hamam mahshi left out<br>埃及经典名菜 |
| `idea\|cairo\|Fatta with lamb, rice and garlic vinegar\|title` | Fatta with lamb, rice and garlic vinegar | ⚑ fatta transliterated as 法塔<br>法塔：羊肉、米饭配蒜醋 |
| `idea\|prague\|Svíčková at a Czech pub\|title` | Svíčková at a Czech pub | ⚑ svíčková transliterated; the note explains it<br>捷克酒馆的斯维奇科娃 |
| `idea\|prague\|The polední menu at an Old Town pub\|title` | The polední menu at an Old Town pub | ⚑ polední menu ("noon menu") as 每日套餐, to keep the meal out of the title<br>老城酒馆的每日套餐 |
| `idea\|prague\|Czech food and dark lager at U Fleků\|title` | Czech food and dark lager at U Fleků | ⚑ U Fleků transliterated as 弗莱库啤酒馆<br>弗莱库啤酒馆的捷克菜和黑啤 |
| `idea\|vienna\|Coffee and pastries at Demel, since 1786\|title` | Coffee and pastries at Demel, since 1786 | ⚑ Demel transliterated as 德梅尔<br>德梅尔的咖啡和糕点，始于 1786 年 |
| `idea\|vienna\|A plate-sized schnitzel at Figlmüller\|title` | A plate-sized schnitzel at Figlmüller | ⚑ Figlmüller transliterated as 菲格穆勒<br>菲格穆勒比盘子还大的炸肉排 |
| `idea\|vienna\|Goulash and a beer at a Beisl\|note` | A Beisl is a Viennese pub | ⚑ Beisl transliterated as 拜斯尔; the title says 小酒馆<br>维也纳人管小酒馆叫“拜斯尔” |
| `idea\|vienna\|Pork knuckle and Budvar at the Prater's Schweizerhaus\|title` | Pork knuckle and Budvar at the Prater's Schweizerhaus | ⚑ Budvar (the Czech beer, not Budweiser) transliterated as 布德瓦; Schweizerhaus as 瑞士之家<br>普拉特瑞士之家的烤猪肘和布德瓦啤酒 |
| `idea\|marrakech\|Tanjia and mechoui in Mechoui Alley\|title` | Tanjia and mechoui in Mechoui Alley | ⚑ tanjia transliterated as 坦吉亚; Mechoui Alley translated as 烤羊肉巷<br>烤羊肉巷的坦吉亚和烤全羊 |
| `idea\|marrakech\|Pastilla, a sweet and savory pie\|title` | Pastilla, a sweet and savory pie | ⚑ pastilla transliterated as 帕斯蒂拉<br>帕斯蒂拉：甜咸交织的馅饼 |
| `idea\|marrakech\|Harira soup with dates and chebakia\|title` | Harira soup with dates and chebakia | ⚑ chebakia rendered as what it is (芝麻蜜糖花)<br>哈里拉汤配椰枣和芝麻蜜糖花 |
| `idea\|new-york\|A bagel with lox and cream cheese\|note` | Ask for a schmear | ⚑ schmear kept in Latin: it's what you say when ordering<br>点单说要 schmear（抹奶酪） |
| `idea\|new-york\|A mutton chop at Keens Steakhouse, since 1885\|title` | A mutton chop at Keens Steakhouse, since 1885 | ⚑ Keens transliterated as 基恩斯<br>基恩斯牛排馆的羊排，始于 1885 年 |
| `idea\|new-york\|Pizza at John's of Bleecker Street, since 1929\|title` | Pizza at John's of Bleecker Street, since 1929 | ⚑ John's of Bleecker Street translated as 布利克街的约翰披萨店<br>布利克街的约翰披萨店，始于 1929 年 |
| `idea\|new-york\|The River Café's skyline view under the bridge\|title` | The River Café's skyline view under the bridge | ⚑ The River Café translated as 河畔咖啡馆<br>大桥下河畔咖啡馆的天际线美景 |
| `idea\|san-francisco\|Sourdough at Boudin Bakery, since 1849\|title` | Sourdough at Boudin Bakery, since 1849 | ⚑ Boudin transliterated as 博丹<br>博丹面包店的酸面包，始于 1849 年 |
| `idea\|san-francisco\|A Mission-style burrito at a taquería\|note` | Order it super | ⚑ super kept in Latin: it's what you say when ordering<br>点 super 款，料更足 |
| `idea\|toronto\|A double-double at Tim Hortons\|title` | A double-double at Tim Hortons | ⚑ Tim Hortons kept in Latin, as its signs read (in China it brands as Tims 天好咖啡)<br>Tim Hortons 的“双双”咖啡 |
| `idea\|toronto\|A peameal bacon sandwich at St. Lawrence Market\|note` | Carousel Bakery made it famous | ⚑ Carousel Bakery translated as 旋转木马面包店<br>旋转木马面包店让它出了名 |
| `idea\|buenos-aires\|Medialunas and café con leche at a café\|note` | Order them de manteca, with butter | ⚑ de manteca kept in Latin: it's what you say when ordering<br>点 de manteca，即黄油款 |
| `idea\|buenos-aires\|Coffee and medialunas at La Biela in Recoleta\|title` | Coffee and medialunas at La Biela in Recoleta | ⚑ La Biela transliterated as 拉比耶拉<br>雷科莱塔拉比耶拉咖啡馆的咖啡和小牛角包 |
| `idea\|buenos-aires\|Milanesa with fries at a bodegón\|note` | A bodegón is an old-school canteen | ⚑ bodegón transliterated as 博德贡; the title says 老派小馆<br>当地人管老派家常馆子叫“博德贡” |
| `idea\|buenos-aires\|Fugazzeta at Pizzería Güerrín on Corrientes\|title` | Fugazzeta at Pizzería Güerrín on Corrientes | ⚑ Güerrín transliterated as 圭林; fugazzeta rendered as 洋葱芝士披萨<br>科连特斯大道圭林披萨店的洋葱芝士披萨 |
| `idea\|buenos-aires\|A riverside parrilla on Tigre's Paseo Victorica\|title` | A riverside parrilla on Tigre's Paseo Victorica | ⚑ Paseo Victorica transliterated as 维多利卡步道<br>蒂格雷维多利卡步道的河畔烤肉馆 |
| `idea\|buenos-aires\|Bife de chorizo at a parrilla\|note` | Order it jugoso for medium-rare | ⚑ jugoso kept in Latin: it's what you say when ordering<br>要三分熟就点 jugoso |
| `idea\|buenos-aires\|Sorrentinos or ñoquis at a bodegón\|title` | Sorrentinos or ñoquis at a bodegón | ⚑ sorrentinos (big round stuffed pasta) transliterated as 索伦蒂诺<br>老派小馆的索伦蒂诺或土豆团子 |
| `area\|seattle\|Downtown` | Downtown | 市中心 |
| `area\|seattle\|Pioneer Square` | Pioneer Square | 先锋广场 |
| `area\|seattle\|Queen Anne` | Queen Anne | 安妮女王区 |
| `area\|seattle\|Capitol Hill` | Capitol Hill | 国会山 |
| `area\|seattle\|Lake Union` | Lake Union | 联合湖 |
| `area\|seattle\|Ballard` | Ballard | 巴拉德 |
| `area\|seattle\|Bainbridge Island` | Bainbridge Island | 班布里奇岛 |
| `area\|tijuana\|Zona Centro` | Zona Centro | 中心区 |
| `area\|tijuana\|Playas de Tijuana` | Playas de Tijuana | 蒂华纳海滩 |
| `area\|tijuana\|Valle de Guadalupe` | Valle de Guadalupe | 瓜达卢佩谷 |
| `area\|tijuana\|Rosarito` | Rosarito | 罗萨里托 |
| `area\|los-angeles\|Downtown` | Downtown | 市中心 |
| `area\|los-angeles\|Hollywood` | Hollywood | 好莱坞 |
| `area\|los-angeles\|West Hollywood` | West Hollywood | 西好莱坞 |
| `area\|los-angeles\|Fairfax` | Fairfax | 费尔法克斯 |
| `area\|los-angeles\|Koreatown` | Koreatown | 韩国城 |
| `area\|los-angeles\|Santa Monica` | Santa Monica | 圣莫尼卡 |
| `area\|los-angeles\|Malibu` | Malibu | 马里布 |
| `area\|los-angeles\|Brentwood` | Brentwood | 布伦特伍德 |
| `area\|los-angeles\|Burbank` | Burbank | 伯班克 |
| `area\|paris\|Louvre` | Louvre | 卢浮宫 |
| `area\|paris\|Île de la Cité` | Île de la Cité | 西岱岛 |
| `area\|paris\|Le Marais` | Le Marais | 玛黑区 |
| `area\|paris\|Saint-Germain` | Saint-Germain | 圣日耳曼 |
| `area\|paris\|Eiffel Tower` | Eiffel Tower | 埃菲尔铁塔 |
| `area\|paris\|Champs-Élysées` | Champs-Élysées | 香榭丽舍 |
| `area\|paris\|Montmartre` | Montmartre | 蒙马特 |
| `area\|paris\|Canal Saint-Martin` | Canal Saint-Martin | 圣马丁运河 |
| `area\|paris\|Versailles` | Versailles | 凡尔赛 |
| `area\|london\|Westminster` | Westminster | 威斯敏斯特 |
| `area\|london\|West End` | West End | 西区 |
| `area\|london\|South Bank` | South Bank | 南岸 |
| `area\|london\|Bloomsbury` | Bloomsbury | 布卢姆斯伯里 |
| `area\|london\|Kensington` | Kensington | 肯辛顿 |
| `area\|london\|Camden` | Camden | 卡姆登 |
| `area\|dubai\|Downtown Dubai` | Downtown Dubai | 迪拜市中心 |
| `area\|dubai\|Jumeirah` | Jumeirah | 朱美拉 |
| `area\|dubai\|Bur Dubai` | Bur Dubai | 布尔迪拜 |
| `area\|dubai\|Dubai Marina` | Dubai Marina | 迪拜码头 |
| `area\|dubai\|Dubai Desert` | Dubai Desert | 迪拜沙漠 |
| `area\|dubai\|Abu Dhabi` | Abu Dhabi | 阿布扎比 |
| `area\|tokyo\|Asakusa` | Asakusa | 浅草 |
| `area\|tokyo\|Ueno` | Ueno | 上野 |
| `area\|tokyo\|Akihabara` | Akihabara | 秋叶原 |
| `area\|tokyo\|Ginza` | Ginza | 银座 |
| `area\|tokyo\|Shinjuku` | Shinjuku | 新宿 |
| `area\|tokyo\|Shibuya` | Shibuya | 涩谷 |
| `area\|tokyo\|Toyosu` | Toyosu | 丰洲 |
| `area\|tokyo\|Kamakura` | Kamakura | 镰仓 |
| `area\|kuala-lumpur\|KLCC` | KLCC | 吉隆坡城中城 |
| `area\|kuala-lumpur\|Bukit Bintang` | Bukit Bintang | 武吉免登 |
| `area\|kuala-lumpur\|Bukit Nanas` | Bukit Nanas | 武吉纳纳斯 |
| `area\|kuala-lumpur\|Chinatown` | Chinatown | 唐人街 |
| `area\|kuala-lumpur\|Merdeka Square` | Merdeka Square | 独立广场 |
| `area\|kuala-lumpur\|Lake Gardens` | Lake Gardens | 湖滨公园 |
| `area\|kuala-lumpur\|Kampung Baru` | Kampung Baru | 甘榜巴鲁 |
| `area\|kuala-lumpur\|Batu Caves` | Batu Caves | 黑风洞 |
| `area\|istanbul\|Sultanahmet` | Sultanahmet | 苏丹艾哈迈德 |
| `area\|istanbul\|Grand Bazaar` | Grand Bazaar | 大巴扎 |
| `area\|istanbul\|Eminönü` | Eminönü | 埃米诺努 |
| `area\|istanbul\|Beyoğlu` | Beyoğlu | 贝伊奥卢 |
| `area\|istanbul\|Beşiktaş` | Beşiktaş | 贝西克塔什 |
| `area\|istanbul\|Kadıköy` | Kadıköy | 卡德柯伊 |
| `area\|istanbul\|Emirgan` | Emirgan | 埃米尔甘 |
| `area\|istanbul\|Princes' Islands` | Princes' Islands | 王子群岛 |
| `area\|singapore\|Marina Bay` | Marina Bay | 滨海湾 |
| `area\|singapore\|Civic District` | Civic District | 市政区 |
| `area\|singapore\|Clarke Quay` | Clarke Quay | 克拉码头 |
| `area\|singapore\|Chinatown` | Chinatown | 牛车水 |
| `area\|singapore\|Little India` | Little India | 小印度 |
| `area\|singapore\|Botanic Gardens` | Botanic Gardens | 植物园 |
| `area\|singapore\|Sentosa` | Sentosa | 圣淘沙 |
| `area\|singapore\|East Coast` | East Coast | 东海岸 |
| `area\|singapore\|Mandai` | Mandai | 万礼 |
| `area\|chicago\|The Loop` | The Loop | 卢普区 |
| `area\|chicago\|Museum Campus` | Museum Campus | 博物馆园区 |
| `area\|chicago\|Streeterville` | Streeterville | 斯特里特维尔 |
| `area\|chicago\|West Loop` | West Loop | 西卢普区 |
| `area\|chicago\|Lincoln Park` | Lincoln Park | 林肯公园 |
| `area\|beijing\|Tiananmen` | Tiananmen | 天安门 |
| `area\|beijing\|Temple of Heaven` | Temple of Heaven | 天坛 |
| `area\|beijing\|Shichahai` | Shichahai | 什刹海 |
| `area\|beijing\|Lama Temple` | Lama Temple | 雍和宫 |
| `area\|beijing\|Wangfujing` | Wangfujing | 王府井 |
| `area\|beijing\|Summer Palace` | Summer Palace | 颐和园 |
| `area\|beijing\|798 Art District` | 798 Art District | 798 艺术区 |
| `area\|beijing\|Mutianyu` | Mutianyu | 慕田峪 |
| `area\|amsterdam\|Centrum` | Centrum | 中心区 |
| `area\|amsterdam\|Jordaan` | Jordaan | 约丹区 |
| `area\|amsterdam\|Museumplein` | Museumplein | 博物馆广场 |
| `area\|amsterdam\|De Pijp` | De Pijp | 德派普 |
| `area\|amsterdam\|Oud-West` | Oud-West | 老西区 |
| `area\|amsterdam\|Noord` | Noord | 北区 |
| `area\|amsterdam\|Keukenhof` | Keukenhof | 库肯霍夫 |
| `area\|atlanta\|Downtown` | Downtown | 市中心 |
| `area\|atlanta\|Midtown` | Midtown | 中城 |
| `area\|atlanta\|Old Fourth Ward` | Old Fourth Ward | 老第四区 |
| `area\|atlanta\|Sweet Auburn` | Sweet Auburn | 甜蜜奥本 |
| `area\|atlanta\|Stone Mountain` | Stone Mountain | 石山 |
| `area\|dallas-fort-worth\|Downtown Dallas` | Downtown Dallas | 达拉斯市中心 |
| `area\|dallas-fort-worth\|Arts District` | Arts District | 艺术区 |
| `area\|dallas-fort-worth\|Bishop Arts District` | Bishop Arts District | 主教艺术区 |
| `area\|dallas-fort-worth\|White Rock Lake` | White Rock Lake | 白石湖 |
| `area\|dallas-fort-worth\|Fort Worth Stockyards` | Fort Worth Stockyards | 沃思堡牲畜交易场 |
| `area\|dallas-fort-worth\|Cultural District` | Cultural District | 文化区 |
| `area\|dallas-fort-worth\|Arlington` | Arlington | 阿灵顿 |
| `area\|delhi\|Old Delhi` | Old Delhi | 旧德里 |
| `area\|delhi\|India Gate` | India Gate | 印度门 |
| `area\|delhi\|Lodhi Garden` | Lodhi Garden | 洛迪花园 |
| `area\|delhi\|Nizamuddin` | Nizamuddin | 尼扎姆丁 |
| `area\|delhi\|Mehrauli` | Mehrauli | 梅劳利 |
| `area\|delhi\|Hauz Khas` | Hauz Khas | 豪兹卡斯 |
| `area\|delhi\|Akshardham` | Akshardham | 阿克沙尔达姆 |
| `area\|delhi\|Agra` | Agra | 阿格拉 |
| `area\|denver\|LoDo` | LoDo | 下城区 |
| `area\|denver\|Civic Center` | Civic Center | 市政中心 |
| `area\|denver\|Highland` | Highland | 高地区 |
| `area\|denver\|Golden` | Golden | 戈尔登 |
| `area\|denver\|Red Rocks` | Red Rocks | 红石 |
| `area\|denver\|Rocky Mountain NP` | Rocky Mountain NP | 落基山国家公园 |
| `area\|denver\|Summit County` | Summit County | 萨米特县 |
| `area\|guangzhou\|Zhujiang New Town` | Zhujiang New Town | 珠江新城 |
| `area\|guangzhou\|Yuexiu` | Yuexiu | 越秀 |
| `area\|guangzhou\|Beijing Road` | Beijing Road | 北京路 |
| `area\|guangzhou\|Xiguan` | Xiguan | 西关 |
| `area\|guangzhou\|Shamian Island` | Shamian Island | 沙面 |
| `area\|guangzhou\|Baiyun Mountain` | Baiyun Mountain | 白云山 |
| `area\|guangzhou\|Foshan` | Foshan | 佛山 |
| `area\|madrid\|Sol` | Sol | 太阳门 |
| `area\|madrid\|Paseo del Prado` | Paseo del Prado | 普拉多大道 |
| `area\|madrid\|Retiro` | Retiro | 丽池 |
| `area\|madrid\|Palacio` | Palacio | 王宫区 |
| `area\|madrid\|Gran Vía` | Gran Vía | 格兰大道 |
| `area\|madrid\|Plaza de España` | Plaza de España | 西班牙广场 |
| `area\|madrid\|Toledo` | Toledo | 托莱多 |
| `area\|seoul\|Jongno` | Jongno | 钟路 |
| `area\|seoul\|Myeongdong` | Myeongdong | 明洞 |
| `area\|seoul\|Namsan` | Namsan | 南山 |
| `area\|seoul\|Hongdae` | Hongdae | 弘大 |
| `area\|seoul\|Yeouido` | Yeouido | 汝矣岛 |
| `area\|seoul\|Yongsan` | Yongsan | 龙山 |
| `area\|shanghai\|The Bund` | The Bund | 外滩 |
| `area\|shanghai\|Old Town` | Old Town | 老城厢 |
| `area\|shanghai\|People's Square` | People's Square | 人民广场 |
| `area\|shanghai\|French Concession` | French Concession | 法租界 |
| `area\|shanghai\|Pudong` | Pudong | 浦东 |
| `area\|shanghai\|Jing'an` | Jing'an | 静安 |
| `area\|shanghai\|Zhujiajiao` | Zhujiajiao | 朱家角 |
| `area\|shenzhen\|Futian` | Futian | 福田 |
| `area\|shenzhen\|Overseas Chinese Town` | Overseas Chinese Town | 华侨城 |
| `area\|shenzhen\|Dongmen` | Dongmen | 东门 |
| `area\|shenzhen\|Shekou` | Shekou | 蛇口 |
| `area\|shenzhen\|Shenzhen Bay` | Shenzhen Bay | 深圳湾 |
| `area\|shenzhen\|Dafen` | Dafen | 大芬 |
| `area\|shenzhen\|Dameisha` | Dameisha | 大梅沙 |
| `area\|shenzhen\|Dapeng` | Dapeng | 大鹏 |
| `area\|cancun\|Hotel Zone` | Hotel Zone | 酒店区 |
| `area\|cancun\|Downtown` | Downtown | 市中心 |
| `area\|cancun\|Isla Mujeres` | Isla Mujeres | 女人岛 |
| `area\|cancun\|Puerto Morelos` | Puerto Morelos | 莫雷洛斯港 |
| `area\|cancun\|Chichén Itzá` | Chichén Itzá | 奇琴伊察 |
| `area\|cancun\|Tulum` | Tulum | 图卢姆 |
| `area\|los-cabos\|Cabo San Lucas` | Cabo San Lucas | 卡波圣卢卡斯 |
| `area\|los-cabos\|Tourist Corridor` | Tourist Corridor | 旅游走廊 |
| `area\|los-cabos\|San José del Cabo` | San José del Cabo | 圣何塞德尔卡波 |
| `area\|los-cabos\|Todos Santos` | Todos Santos | 托多斯桑托斯 |
| `area\|los-cabos\|Cabo Pulmo` | Cabo Pulmo | 卡波普尔莫 |
| `area\|puerto-vallarta\|El Centro` | El Centro | 市中心 |
| `area\|puerto-vallarta\|Romantic Zone` | Romantic Zone | 浪漫区 |
| `area\|puerto-vallarta\|South Shore` | South Shore | 南岸 |
| `area\|puerto-vallarta\|Yelapa` | Yelapa | 耶拉帕 |
| `area\|puerto-vallarta\|Sayulita` | Sayulita | 萨尤利塔 |
| `area\|honolulu\|Waikiki` | Waikiki | 威基基 |
| `area\|honolulu\|Ala Moana` | Ala Moana | 阿拉莫阿纳 |
| `area\|honolulu\|Downtown` | Downtown | 市中心 |
| `area\|honolulu\|Pearl Harbor` | Pearl Harbor | 珍珠港 |
| `area\|honolulu\|Manoa` | Manoa | 马诺阿 |
| `area\|honolulu\|Kalihi` | Kalihi | 卡利希 |
| `area\|honolulu\|East Oahu` | East Oahu | 瓦胡岛东部 |
| `area\|honolulu\|North Shore` | North Shore | 北岸 |
| `area\|bali\|Ubud` | Ubud | 乌布 |
| `area\|bali\|Kintamani` | Kintamani | 金塔马尼 |
| `area\|bali\|Uluwatu` | Uluwatu | 乌鲁瓦图 |
| `area\|bali\|Jimbaran` | Jimbaran | 金巴兰 |
| `area\|bali\|Canggu` | Canggu | 仓古 |
| `area\|bali\|Seminyak` | Seminyak | 水明漾 |
| `area\|bali\|Tanah Lot` | Tanah Lot | 海神庙 |
| `area\|bali\|Nusa Penida` | Nusa Penida | 佩尼达岛 |
| `area\|phuket\|Phuket Town` | Phuket Town | 普吉镇 |
| `area\|phuket\|Patong` | Patong | 芭东 |
| `area\|phuket\|Kata` | Kata | 卡塔 |
| `area\|phuket\|Chalong` | Chalong | 查龙 |
| `area\|phuket\|Rawai` | Rawai | 拉威 |
| `area\|phuket\|Thalang` | Thalang | 塔朗 |
| `area\|phuket\|Phi Phi Islands` | Phi Phi Islands | 皮皮岛 |
| `area\|phuket\|Phang Nga Bay` | Phang Nga Bay | 攀牙湾 |
| `area\|rio-de-janeiro\|Copacabana` | Copacabana | 科帕卡巴纳 |
| `area\|rio-de-janeiro\|Ipanema` | Ipanema | 伊帕内玛 |
| `area\|rio-de-janeiro\|Urca` | Urca | 乌尔卡 |
| `area\|rio-de-janeiro\|Tijuca National Park` | Tijuca National Park | 蒂茹卡国家公园 |
| `area\|rio-de-janeiro\|Jardim Botânico` | Jardim Botânico | 植物园区 |
| `area\|rio-de-janeiro\|Lapa` | Lapa | 拉帕 |
| `area\|rio-de-janeiro\|Santa Teresa` | Santa Teresa | 圣特雷莎 |
| `area\|rio-de-janeiro\|Centro` | Centro | 市中心 |
| `area\|sydney\|Circular Quay` | Circular Quay | 环形码头 |
| `area\|sydney\|The Rocks` | The Rocks | 岩石区 |
| `area\|sydney\|Bondi` | Bondi | 邦迪 |
| `area\|sydney\|Manly` | Manly | 曼利 |
| `area\|sydney\|Mosman` | Mosman | 莫斯曼 |
| `area\|sydney\|Watsons Bay` | Watsons Bay | 屈臣氏湾 |
| `area\|sydney\|Darling Harbour` | Darling Harbour | 达令港 |
| `area\|sydney\|Blue Mountains` | Blue Mountains | 蓝山 |
| `area\|barcelona\|El Born` | El Born | 博恩区 |
| `area\|barcelona\|Gothic Quarter` | Gothic Quarter | 哥特区 |
| `area\|barcelona\|El Raval` | El Raval | 拉瓦尔区 |
| `area\|barcelona\|Barceloneta` | Barceloneta | 巴塞罗内塔 |
| `area\|barcelona\|Eixample` | Eixample | 扩展区 |
| `area\|barcelona\|Gràcia` | Gràcia | 格拉西亚区 |
| `area\|barcelona\|Montjuïc` | Montjuïc | 蒙锥克 |
| `area\|barcelona\|Montserrat` | Montserrat | 蒙特塞拉特 |
| `area\|lisbon\|Alfama` | Alfama | 阿尔法玛 |
| `area\|lisbon\|Baixa` | Baixa | 拜沙 |
| `area\|lisbon\|Chiado` | Chiado | 希亚多 |
| `area\|lisbon\|Bairro Alto` | Bairro Alto | 上城区 |
| `area\|lisbon\|Cais do Sodré` | Cais do Sodré | 索德雷码头 |
| `area\|lisbon\|Belém` | Belém | 贝伦 |
| `area\|lisbon\|Alcântara` | Alcântara | 阿尔坎塔拉 |
| `area\|lisbon\|Parque das Nações` | Parque das Nações | 万国公园 |
| `area\|lisbon\|Sintra` | Sintra | 辛特拉 |
| `area\|vancouver\|North Vancouver` | North Vancouver | 北温哥华 |
| `area\|vancouver\|Stanley Park` | Stanley Park | 斯坦利公园 |
| `area\|vancouver\|Gastown` | Gastown | 煤气镇 |
| `area\|vancouver\|Granville Island` | Granville Island | 格兰维尔岛 |
| `area\|vancouver\|Mount Pleasant` | Mount Pleasant | 快乐山 |
| `area\|vancouver\|Whistler` | Whistler | 惠斯勒 |
| `area\|reykjavik\|Downtown` | Downtown | 市中心 |
| `area\|reykjavik\|Old Harbour` | Old Harbour | 老港 |
| `area\|reykjavik\|Kópavogur` | Kópavogur | 科帕沃于尔 |
| `area\|reykjavik\|Reykjanes` | Reykjanes | 雷克雅内斯 |
| `area\|reykjavik\|Golden Circle` | Golden Circle | 黄金圈 |
| `area\|reykjavik\|South Coast` | South Coast | 南岸 |
| `area\|queenstown\|Town Centre` | Town Centre | 镇中心 |
| `area\|queenstown\|Arthurs Point` | Arthurs Point | 亚瑟角 |
| `area\|queenstown\|Gibbston` | Gibbston | 吉布斯顿 |
| `area\|queenstown\|Arrowtown` | Arrowtown | 箭镇 |
| `area\|queenstown\|Coronet Peak` | Coronet Peak | 科罗内特峰 |
| `area\|queenstown\|Milford Sound` | Milford Sound | 米尔福德峡湾 |
| `area\|queenstown\|Glenorchy` | Glenorchy | 格林诺奇 |
| `area\|cusco\|Historic Centre` | Historic Centre | 历史城区 |
| `area\|cusco\|San Blas` | San Blas | 圣布拉斯 |
| `area\|cusco\|Sacsayhuamán` | Sacsayhuamán | 萨克塞瓦曼 |
| `area\|cusco\|Sacred Valley` | Sacred Valley | 圣谷 |
| `area\|cusco\|Machu Picchu` | Machu Picchu | 马丘比丘 |
| `area\|cusco\|Rainbow Mountain` | Rainbow Mountain | 彩虹山 |
| `area\|san-jose-costa-rica\|Downtown` | Downtown | 市中心 |
| `area\|san-jose-costa-rica\|Barrio Escalante` | Barrio Escalante | 埃斯卡兰特区 |
| `area\|san-jose-costa-rica\|La Sabana` | La Sabana | 拉萨瓦纳 |
| `area\|san-jose-costa-rica\|Escazú` | Escazú | 埃斯卡苏 |
| `area\|san-jose-costa-rica\|Heredia` | Heredia | 埃雷迪亚 |
| `area\|san-jose-costa-rica\|Poás` | Poás | 波阿斯 |
| `area\|san-jose-costa-rica\|Pacuare River` | Pacuare River | 帕夸雷河 |
| `area\|nairobi\|Langata` | Langata | 兰加塔 |
| `area\|nairobi\|Karen` | Karen | 凯伦 |
| `area\|nairobi\|City Centre` | City Centre | 市中心 |
| `area\|nairobi\|Westlands` | Westlands | 韦斯特兰兹 |
| `area\|nairobi\|Ngong Hills` | Ngong Hills | 恩贡山 |
| `area\|nairobi\|Naivasha` | Naivasha | 奈瓦沙 |
| `area\|nairobi\|Masai Mara` | Masai Mara | 马赛马拉 |
| `area\|cape-town\|Table Mountain` | Table Mountain | 桌山 |
| `area\|cape-town\|Camps Bay` | Camps Bay | 坎普斯湾 |
| `area\|cape-town\|Kirstenbosch` | Kirstenbosch | 克斯滕博斯 |
| `area\|cape-town\|Simon's Town` | Simon's Town | 西蒙镇 |
| `area\|cape-town\|Stellenbosch` | Stellenbosch | 斯泰伦博斯 |
| `area\|cape-town\|Cape Point` | Cape Point | 开普角 |
| `area\|cape-town\|Hermanus` | Hermanus | 赫曼努斯 |
| `area\|banff\|Banff Town` | Banff Town | 班夫镇 |
| `area\|banff\|Lake Louise` | Lake Louise | 路易斯湖 |
| `area\|banff\|Bow Valley Parkway` | Bow Valley Parkway | 弓河谷景观大道 |
| `area\|banff\|Icefields Parkway` | Icefields Parkway | 冰原大道 |
| `area\|banff\|Yoho` | Yoho | 幽鹤 |
| `area\|salt-lake-city\|Downtown` | Downtown | 市中心 |
| `area\|salt-lake-city\|Great Salt Lake` | Great Salt Lake | 大盐湖 |
| `area\|salt-lake-city\|Antelope Island` | Antelope Island | 羚羊岛 |
| `area\|salt-lake-city\|Park City` | Park City | 帕克城 |
| `area\|zurich\|Old Town` | Old Town | 老城 |
| `area\|zurich\|Bahnhofstrasse` | Bahnhofstrasse | 班霍夫大街 |
| `area\|zurich\|Seefeld` | Seefeld | 泽费尔德 |
| `area\|zurich\|Zurich West` | Zurich West | 苏黎世西区 |
| `area\|zurich\|Kilchberg` | Kilchberg | 基尔希贝格 |
| `area\|zurich\|Lucerne` | Lucerne | 卢塞恩 |
| `area\|sapporo\|Odori` | Odori | 大通 |
| `area\|sapporo\|Susukino` | Susukino | 薄野 |
| `area\|sapporo\|Maruyama` | Maruyama | 圆山 |
| `area\|sapporo\|Mount Moiwa` | Mount Moiwa | 藻岩山 |
| `area\|sapporo\|Higashi-ku` | Higashi-ku | 东区 |
| `area\|sapporo\|Miyanosawa` | Miyanosawa | 宫之泽 |
| `area\|sapporo\|Nopporo` | Nopporo | 野幌 |
| `area\|sapporo\|Teine` | Teine | 手稻 |
| `area\|sapporo\|Otaru` | Otaru | 小樽 |
| `area\|sapporo\|Furano` | Furano | 富良野 |
| `area\|lake-tahoe\|South Lake Tahoe` | South Lake Tahoe | 南太浩湖 |
| `area\|lake-tahoe\|Emerald Bay` | Emerald Bay | 翡翠湾 |
| `area\|lake-tahoe\|West Shore` | West Shore | 西岸 |
| `area\|lake-tahoe\|Tahoe City` | Tahoe City | 太浩城 |
| `area\|lake-tahoe\|Olympic Valley` | Olympic Valley | 奥林匹克谷 |
| `area\|lake-tahoe\|Incline Village` | Incline Village | 因克莱恩村 |
| `area\|mexico-city\|Centro Histórico` | Centro Histórico | 历史中心区 |
| `area\|mexico-city\|Chapultepec` | Chapultepec | 查普尔特佩克 |
| `area\|mexico-city\|Polanco` | Polanco | 波兰科 |
| `area\|mexico-city\|Roma-Condesa` | Roma-Condesa | 罗马-孔德萨区 |
| `area\|mexico-city\|Reforma` | Reforma | 改革大道 |
| `area\|mexico-city\|Coyoacán` | Coyoacán | 科约阿坎 |
| `area\|mexico-city\|Xochimilco` | Xochimilco | 霍奇米尔科 |
| `area\|mexico-city\|Teotihuacan` | Teotihuacan | 特奥蒂瓦坎 |
| `area\|lima\|Miraflores` | Miraflores | 米拉弗洛雷斯 |
| `area\|lima\|Barranco` | Barranco | 巴兰科 |
| `area\|lima\|Centro de Lima` | Centro de Lima | 利马历史中心 |
| `area\|lima\|Pachacamac` | Pachacamac | 帕查卡马克 |
| `area\|bangkok\|Old City` | Old City | 老城区 |
| `area\|bangkok\|Riverside` | Riverside | 湄南河畔 |
| `area\|bangkok\|Chinatown` | Chinatown | 唐人街 |
| `area\|bangkok\|Siam` | Siam | 暹罗 |
| `area\|bangkok\|Silom` | Silom | 是隆 |
| `area\|bangkok\|Chatuchak` | Chatuchak | 乍都乍 |
| `area\|bangkok\|Ayutthaya` | Ayutthaya | 大城 |
| `area\|bangkok\|Damnoen Saduak` | Damnoen Saduak | 丹嫩沙多 |
| `area\|kyoto-osaka\|Higashiyama` | Higashiyama | 东山 |
| `area\|kyoto-osaka\|Central Kyoto` | Central Kyoto | 京都市中心 |
| `area\|kyoto-osaka\|Fushimi` | Fushimi | 伏见 |
| `area\|kyoto-osaka\|Arashiyama` | Arashiyama | 岚山 |
| `area\|kyoto-osaka\|Northwest Kyoto` | Northwest Kyoto | 京都西北部 |
| `area\|kyoto-osaka\|Shinsekai` | Shinsekai | 新世界 |
| `area\|kyoto-osaka\|Osaka Castle` | Osaka Castle | 大阪城 |
| `area\|kyoto-osaka\|Nara` | Nara | 奈良 |
| `area\|hong-kong\|Central` | Central | 中环 |
| `area\|hong-kong\|Sheung Wan` | Sheung Wan | 上环 |
| `area\|hong-kong\|The Peak` | The Peak | 太平山顶 |
| `area\|hong-kong\|Tsim Sha Tsui` | Tsim Sha Tsui | 尖沙咀 |
| `area\|hong-kong\|West Kowloon` | West Kowloon | 西九龙 |
| `area\|hong-kong\|Yau Ma Tei` | Yau Ma Tei | 油麻地 |
| `area\|hong-kong\|Southern District` | Southern District | 南区 |
| `area\|hong-kong\|Lantau` | Lantau | 大屿山 |
| `area\|hong-kong\|Macau` | Macau | 澳门 |
| `area\|new-orleans\|French Quarter` | French Quarter | 法国区 |
| `area\|new-orleans\|Marigny` | Marigny | 马里尼 |
| `area\|new-orleans\|Garden District` | Garden District | 花园区 |
| `area\|new-orleans\|Warehouse District` | Warehouse District | 仓库区 |
| `area\|new-orleans\|Mid-City` | Mid-City | 中城区 |
| `area\|new-orleans\|Jean Lafitte` | Jean Lafitte | 让·拉菲特 |
| `area\|rome\|Centro Storico` | Centro Storico | 历史中心区 |
| `area\|rome\|Ancient Rome` | Ancient Rome | 古罗马区 |
| `area\|rome\|Vatican` | Vatican | 梵蒂冈 |
| `area\|rome\|Piazza di Spagna` | Piazza di Spagna | 西班牙广场 |
| `area\|rome\|Villa Borghese` | Villa Borghese | 博尔盖塞别墅 |
| `area\|rome\|Tivoli` | Tivoli | 蒂沃利 |
| `area\|athens\|Acropolis` | Acropolis | 卫城 |
| `area\|athens\|Plaka` | Plaka | 普拉卡 |
| `area\|athens\|Monastiraki` | Monastiraki | 莫纳斯提拉奇 |
| `area\|athens\|Psyrri` | Psyrri | 普西里 |
| `area\|athens\|Syntagma` | Syntagma | 宪法广场 |
| `area\|athens\|Kolonaki` | Kolonaki | 科洛纳基 |
| `area\|athens\|Athens Riviera` | Athens Riviera | 雅典里维埃拉 |
| `area\|athens\|Sounion` | Sounion | 苏尼翁 |
| `area\|cairo\|Giza` | Giza | 吉萨 |
| `area\|cairo\|Downtown` | Downtown | 市中心 |
| `area\|cairo\|Islamic Cairo` | Islamic Cairo | 伊斯兰开罗 |
| `area\|cairo\|Coptic Cairo` | Coptic Cairo | 科普特开罗 |
| `area\|cairo\|Zamalek` | Zamalek | 扎马雷克 |
| `area\|cairo\|Saqqara` | Saqqara | 萨卡拉 |
| `area\|prague\|Old Town` | Old Town | 老城 |
| `area\|prague\|Josefov` | Josefov | 约瑟夫城 |
| `area\|prague\|Malá Strana` | Malá Strana | 小城 |
| `area\|prague\|Hradčany` | Hradčany | 城堡区 |
| `area\|prague\|New Town` | New Town | 新城 |
| `area\|prague\|Vyšehrad` | Vyšehrad | 高堡 |
| `area\|prague\|Letná` | Letná | 莱特纳 |
| `area\|prague\|Kutná Hora` | Kutná Hora | 库特纳霍拉 |
| `area\|vienna\|Innere Stadt` | Innere Stadt | 内城 |
| `area\|vienna\|Schönbrunn` | Schönbrunn | 美泉宫 |
| `area\|vienna\|Leopoldstadt` | Leopoldstadt | 利奥波德城 |
| `area\|vienna\|Grinzing` | Grinzing | 格林津 |
| `area\|vienna\|Wachau` | Wachau | 瓦豪河谷 |
| `area\|marrakech\|Medina` | Medina | 老城 |
| `area\|marrakech\|Kasbah` | Kasbah | 卡斯巴 |
| `area\|marrakech\|Guéliz` | Guéliz | 盖利兹 |
| `area\|marrakech\|Agafay` | Agafay | 阿加菲 |
| `area\|marrakech\|Atlas Mountains` | Atlas Mountains | 阿特拉斯山脉 |
| `area\|new-york\|Midtown` | Midtown | 中城 |
| `area\|new-york\|Lower Manhattan` | Lower Manhattan | 下曼哈顿 |
| `area\|new-york\|Lower East Side` | Lower East Side | 下东区 |
| `area\|new-york\|Greenwich Village` | Greenwich Village | 格林威治村 |
| `area\|new-york\|Chelsea` | Chelsea | 切尔西 |
| `area\|new-york\|Central Park` | Central Park | 中央公园 |
| `area\|new-york\|Upper East Side` | Upper East Side | 上东区 |
| `area\|new-york\|DUMBO` | DUMBO | 丹波 |
| `area\|san-francisco\|Embarcadero` | Embarcadero | 内河码头 |
| `area\|san-francisco\|Fisherman's Wharf` | Fisherman's Wharf | 渔人码头 |
| `area\|san-francisco\|North Beach` | North Beach | 北滩 |
| `area\|san-francisco\|Mission` | Mission | 教会区 |
| `area\|san-francisco\|Golden Gate Park` | Golden Gate Park | 金门公园 |
| `area\|san-francisco\|Twin Peaks` | Twin Peaks | 双子峰 |
| `area\|san-francisco\|Alamo Square` | Alamo Square | 阿拉莫广场 |
| `area\|san-francisco\|Marin` | Marin | 马林县 |
| `area\|san-francisco\|Wine Country` | Wine Country | 葡萄酒乡 |
| `area\|toronto\|Downtown` | Downtown | 市中心 |
| `area\|toronto\|Old Town` | Old Town | 老城区 |
| `area\|toronto\|Distillery District` | Distillery District | 酿酒厂区 |
| `area\|toronto\|Kensington-Chinatown` | Kensington-Chinatown | 肯辛顿-唐人街 |
| `area\|toronto\|Yorkville` | Yorkville | 约克维尔 |
| `area\|toronto\|Casa Loma` | Casa Loma | 卡萨罗马 |
| `area\|toronto\|Toronto Islands` | Toronto Islands | 多伦多群岛 |
| `area\|toronto\|Niagara Falls` | Niagara Falls | 尼亚加拉瀑布 |
| `area\|buenos-aires\|Palermo` | Palermo | 巴勒莫 |
| `area\|buenos-aires\|Recoleta` | Recoleta | 雷科莱塔 |
| `area\|buenos-aires\|San Telmo` | San Telmo | 圣特尔莫 |
| `area\|buenos-aires\|La Boca` | La Boca | 博卡 |
| `area\|buenos-aires\|Puerto Madero` | Puerto Madero | 马德罗港 |
| `area\|buenos-aires\|Tigre` | Tigre | 蒂格雷 |
| `idea\|seattle\|Sunrise over Elliott Bay from Kerry Park\|title` | Sunrise over Elliott Bay from Kerry Park | 在凯瑞公园看艾略特湾日出 |
| `idea\|seattle\|Sunrise over Elliott Bay from Kerry Park\|note` | Mount Rainier on a clear day | 天晴时能望见雷尼尔山 |
| `idea\|seattle\|Pike Place Market as the stalls open\|title` | Pike Place Market as the stalls open | 趁摊位开张逛派克市场 |
| `idea\|seattle\|Pike Place Market as the stalls open\|note` | Fish, flowers and first coffee | 鲜鱼、鲜花和第一杯咖啡 |
| `idea\|seattle\|Ferry across Puget Sound to Bainbridge Island\|title` | Ferry across Puget Sound to Bainbridge Island | 乘渡轮横渡普吉特海湾去班布里奇岛 |
| `idea\|seattle\|Ferry across Puget Sound to Bainbridge Island\|note` | Skyline views on the way back | 回程可赏城市天际线 |
| `idea\|seattle\|Chihuly Garden and Glass at Seattle Center\|title` | Chihuly Garden and Glass at Seattle Center | 西雅图中心的奇胡利玻璃花园 |
| `idea\|seattle\|Discovery Park loop to the lighthouse\|title` | Discovery Park loop to the lighthouse | 沿发现公园环线步道走到灯塔 |
| `idea\|seattle\|Space Needle's glass floor and views\|title` | Space Needle's glass floor and views | 太空针塔的玻璃地板与美景 |
| `idea\|seattle\|Museum of Pop Culture beside the Needle\|title` | Museum of Pop Culture beside the Needle | 太空针塔旁的流行文化博物馆 |
| `idea\|seattle\|Ballard Locks and the fish ladder\|title` | Ballard Locks and the fish ladder | 巴拉德船闸和鱼梯 |
| `idea\|seattle\|Ballard Locks and the fish ladder\|note` | Salmon run July to September | 7 至 9 月有鲑鱼洄游 |
| `idea\|seattle\|Underground Tour of old Pioneer Square\|title` | Underground Tour of old Pioneer Square | 先锋广场老城地下之旅 |
| `idea\|seattle\|Underground Tour of old Pioneer Square\|note` | The city buried in 1889 | 1889 年被掩埋的老城区 |
| `idea\|seattle\|Volunteer Park and its conservatory\|title` | Volunteer Park and its conservatory | 志愿者公园和园中温室 |
| `idea\|seattle\|Volunteer Park and its conservatory\|note` | City views from the water tower | 登上水塔眺望城市 |
| `idea\|seattle\|Kayak Lake Union past the houseboats\|title` | Kayak Lake Union past the houseboats | 在联合湖划皮艇，经过水上船屋 |
| `idea\|seattle\|Sunset at Gas Works Park\|title` | Sunset at Gas Works Park | 在煤气厂公园看日落 |
| `idea\|seattle\|Sunset at Gas Works Park\|note` | Skyline across Lake Union | 隔着联合湖看天际线 |
| `idea\|seattle\|The Seattle Great Wheel at dusk\|title` | The Seattle Great Wheel at dusk | 黄昏时乘坐西雅图摩天轮 |
| `idea\|seattle\|The Seattle Great Wheel at dusk\|note` | On the waterfront at Pier 57 | 位于海滨 57 号码头 |
| `idea\|seattle\|Bars and live music along Pike and Pine streets\|title` | Bars and live music along Pike and Pine streets | 派克街和派恩街的酒吧与现场音乐 |
| `idea\|seattle\|Dutch baby pancakes at a neighborhood diner\|title` | Dutch baby pancakes at a neighborhood diner | 街坊小馆的荷兰宝贝松饼 |
| `idea\|seattle\|Dutch baby pancakes at a neighborhood diner\|note` | A Seattle invention | 西雅图首创 |
| `idea\|seattle\|A latte and a pastry at a local roaster\|title` | A latte and a pastry at a local roaster | 本地烘焙咖啡馆的拿铁配糕点 |
| `idea\|seattle\|Smoked salmon on a bagel\|title` | Smoked salmon on a bagel | 烟熏三文鱼贝果 |
| `idea\|seattle\|Smoked salmon on a bagel\|note` | Northwest lox, cured or smoked | 西北风味三文鱼，腌制或烟熏 |
| `idea\|seattle\|Piroshky from a Pike Place bakery\|title` | Piroshky from a Pike Place bakery | 派克市场面包店的俄式馅饼 |
| `idea\|seattle\|Piroshky from a Pike Place bakery\|note` | Beef and cheese is the classic | 牛肉芝士是经典口味 |
| `idea\|seattle\|Scandinavian pastries in Ballard\|title` | Scandinavian pastries in Ballard | 巴拉德的北欧糕点 |
| `idea\|seattle\|Scandinavian pastries in Ballard\|note` | Cardamom buns | 小豆蔻面包卷 |
| `idea\|seattle\|Teriyaki at a neighborhood shop\|title` | Teriyaki at a neighborhood shop | 街坊照烧小店 |
| `idea\|seattle\|Teriyaki at a neighborhood shop\|note` | Seattle's own, chicken over rice | 西雅图特色，照烧鸡肉盖饭 |
| `idea\|seattle\|A bowl of pho at a family-run shop\|title` | A bowl of pho at a family-run shop | 家庭小店的一碗越南河粉 |
| `idea\|seattle\|Poke bowls from a seafood counter\|title` | Poke bowls from a seafood counter | 海鲜柜台的夏威夷波奇饭 |
| `idea\|seattle\|Clam chowder at Pike Place Market\|title` | Clam chowder at Pike Place Market | 派克市场的蛤蜊浓汤 |
| `idea\|seattle\|Clam chowder at Pike Place Market\|note` | Try it in a bread bowl | 试试面包碗装的 |
| `idea\|seattle\|Fish and chips on the waterfront piers\|title` | Fish and chips on the waterfront piers | 海滨码头的炸鱼薯条 |
| `idea\|seattle\|Fish and chips on the waterfront piers\|note` | Eat outside with the gulls | 和海鸥一起在户外吃 |
| `idea\|seattle\|Food stalls in the Seattle Center Armory\|title` | Food stalls in the Seattle Center Armory | 西雅图中心军械库的美食摊 |
| `idea\|seattle\|Food stalls in the Seattle Center Armory\|note` | Steps from the Space Needle | 离太空针塔仅几步之遥 |
| `idea\|seattle\|Cafés along Winslow Way\|note` | A short walk from the ferry | 从渡轮码头步行即到 |
| `idea\|seattle\|Craft beer and small plates in Capitol Hill\|title` | Craft beer and small plates in Capitol Hill | 国会山的精酿啤酒和小食 |
| `idea\|seattle\|Cedar-plank salmon at a Northwest restaurant\|title` | Cedar-plank salmon at a Northwest restaurant | 西北风味餐厅的雪松木板烤三文鱼 |
| `idea\|seattle\|Cedar-plank salmon at a Northwest restaurant\|note` | Ask for wild salmon | 记得点野生三文鱼 |
| `idea\|seattle\|Dungeness crab at a seafood house\|title` | Dungeness crab at a seafood house | 海鲜馆的珍宝蟹 |
| `idea\|seattle\|Dungeness crab at a seafood house\|note` | Order it whole, with butter | 整只点，蘸黄油吃 |
| `idea\|seattle\|Sushi with Pacific Northwest fish\|title` | Sushi with Pacific Northwest fish | 用太平洋西北鲜鱼做的寿司 |
| `idea\|seattle\|Oysters on the half shell in Ballard\|title` | Oysters on the half shell in Ballard | 巴拉德的半壳生蚝 |
| `idea\|seattle\|Oysters on the half shell in Ballard\|note` | Washington oysters | 华盛顿州生蚝 |
| `idea\|seattle\|Pubs and bistros in Lower Queen Anne\|title` | Pubs and bistros in Lower Queen Anne | 下安妮女王区的酒吧和小酒馆 |
| `idea\|seattle\|Pubs and bistros in Lower Queen Anne\|note` | Near the Space Needle | 靠近太空针塔 |
| `idea\|tijuana\|Mercado Hidalgo's chilies, candy and fruit\|title` | Mercado Hidalgo's chilies, candy and fruit | 伊达尔戈市场的辣椒、糖果和水果 |
| `idea\|tijuana\|Day trip to Valle de Guadalupe's wineries\|title` | Day trip to Valle de Guadalupe's wineries | 瓜达卢佩谷酒庄一日游 |
| `idea\|tijuana\|Day trip to Valle de Guadalupe's wineries\|note` | About 90 minutes south | 往南约 90 分钟车程 |
| `idea\|tijuana\|Day trip to Rosarito Beach\|title` | Day trip to Rosarito Beach | 罗萨里托海滩一日游 |
| `idea\|tijuana\|Centro Cultural Tijuana and its dome theater\|title` | Centro Cultural Tijuana and its dome theater | 蒂华纳文化中心和球幕影院 |
| `idea\|tijuana\|The Tijuana Arch and the old downtown\|title` | The Tijuana Arch and the old downtown | 蒂华纳拱门和老城区 |
| `idea\|tijuana\|The cathedral of Our Lady of Guadalupe\|title` | The cathedral of Our Lady of Guadalupe | 瓜达卢佩圣母大教堂 |
| `idea\|tijuana\|Mercado de Artesanías' crafts and pottery\|title` | Mercado de Artesanías' crafts and pottery | 手工艺市场的工艺品和陶器 |
| `idea\|tijuana\|Mercado de Artesanías' crafts and pottery\|note` | Near the border crossing | 靠近边境口岸 |
| `idea\|tijuana\|Playas de Tijuana and the border fence by the sea\|title` | Playas de Tijuana and the border fence by the sea | 蒂华纳海滩和伸入海中的边境围栏 |
| `idea\|tijuana\|Sunset on the Playas boardwalk\|title` | Sunset on the Playas boardwalk | 在蒂华纳海滩木栈道看日落 |
| `idea\|tijuana\|Mariachis in Plaza Santa Cecilia\|title` | Mariachis in Plaza Santa Cecilia | 圣塞西莉亚广场的马里亚奇乐队 |
| `idea\|tijuana\|Live music and mezcal along Sexta Street\|title` | Live music and mezcal along Sexta Street | 第六街的现场音乐和梅斯卡尔酒 |
| `idea\|tijuana\|Chilaquiles at a fonda\|note` | Red or green salsa | 红酱绿酱任选 |
| `idea\|tijuana\|Tamales and atole from a street cart\|title` | Tamales and atole from a street cart | 路边推车的墨西哥粽和玉米热饮 |
| `idea\|tijuana\|Tamales and atole from a street cart\|note` | Early, before they sell out | 趁早去，卖完就没了 |
| `idea\|tijuana\|Café de olla and pan dulce at a panadería\|title` | Café de olla and pan dulce at a panadería | 面包房的陶罐咖啡和墨西哥甜面包 |
| `idea\|tijuana\|Café de olla and pan dulce at a panadería\|note` | Conchas are the classic | 经典款是贝壳面包 |
| `idea\|tijuana\|Machaca with eggs and flour tortillas\|title` | Machaca with eggs and flour tortillas | 牛肉干丝炒蛋配面粉薄饼 |
| `idea\|tijuana\|Machaca with eggs and flour tortillas\|note` | A northern Mexico classic | 墨西哥北部经典 |
| `idea\|tijuana\|Birria tacos on Avenida Revolución\|title` | Birria tacos on Avenida Revolución | 革命大道的炖肉塔可 |
| `idea\|tijuana\|Birria tacos on Avenida Revolución\|note` | Dip them in the consommé | 蘸着炖肉汤吃 |
| `idea\|tijuana\|Tacos de adobada at a street stand\|title` | Tacos de adobada at a street stand | 街边摊的腌烤猪肉塔可 |
| `idea\|tijuana\|Tacos de adobada at a street stand\|note` | Tijuana's al pastor | 蒂华纳版牧羊人烤肉 |
| `idea\|tijuana\|Fish tacos from a Baja stand\|title` | Fish tacos from a Baja stand | 下加州小摊的炸鱼塔可 |
| `idea\|tijuana\|Fish tacos from a Baja stand\|note` | Battered, with cabbage and crema | 裹面糊炸，配卷心菜和酸奶油 |
| `idea\|tijuana\|Seafood cocteles at a marisquería\|title` | Seafood cocteles at a marisquería | 海鲜馆的海鲜鸡尾杯 |
| `idea\|tijuana\|Seafood cocteles at a marisquería\|note` | Shrimp or octopus | 虾或章鱼 |
| `idea\|tijuana\|Tortas from a lonchería near the Arch\|title` | Tortas from a lonchería near the Arch | 拱门旁小吃店的墨西哥三明治 |
| `idea\|tijuana\|Lobster Puerto Nuevo style\|title` | Lobster Puerto Nuevo style | 新港镇风味龙虾 |
| `idea\|tijuana\|Lobster Puerto Nuevo style\|note` | Fried, with beans and flour tortillas | 油炸，配豆泥和面粉薄饼 |
| `idea\|tijuana\|Tasting menus at a Valle de Guadalupe winery\|title` | Tasting menus at a Valle de Guadalupe winery | 瓜达卢佩谷酒庄的品鉴菜单 |
| `idea\|tijuana\|Tasting menus at a Valle de Guadalupe winery\|note` | Book ahead on weekends | 周末建议提前预订 |
| `idea\|tijuana\|Caesar salad where it was born, at Caesar's\|title` | Caesar salad where it was born, at Caesar's | 在发源地凯撒餐厅吃凯撒沙拉 |
| `idea\|tijuana\|Caesar salad where it was born, at Caesar's\|note` | Tossed at the table | 在桌边现场拌制 |
| `idea\|tijuana\|Carne asada tacos at a taquería\|title` | Carne asada tacos at a taquería | 塔可店的炭烤牛肉塔可 |
| `idea\|tijuana\|Carne asada tacos at a taquería\|note` | Grilled over mesquite | 用牧豆树木炭烤制 |
| `idea\|tijuana\|Pozole at a cenaduría\|title` | Pozole at a cenaduría | 小馆里的墨西哥玉米肉汤 |
| `idea\|tijuana\|Pozole at a cenaduría\|note` | Red pozole with all the toppings | 红汤版，配料加满 |
| `idea\|tijuana\|Enchiladas and mole at a family fonda\|title` | Enchiladas and mole at a family fonda | 家庭小馆的辣酱卷饼和莫莱酱 |
| `idea\|tijuana\|Baja Med cooking in Zona Río\|title` | Baja Med cooking in Zona Río | 河畔区的下加州地中海料理 |
| `idea\|tijuana\|Baja Med cooking in Zona Río\|note` | Tijuana's own cuisine | 蒂华纳独创菜系 |
| `idea\|tijuana\|Grilled fish on the Playas boardwalk\|title` | Grilled fish on the Playas boardwalk | 蒂华纳海滩木栈道的烤鱼 |
| `idea\|los-angeles\|Griffith Park trail at sunrise\|title` | Griffith Park trail at sunrise | 日出时走格里菲斯公园步道 |
| `idea\|los-angeles\|Griffith Park trail at sunrise\|note` | Hollywood Sign views | 可以望见好莱坞标志 |
| `idea\|los-angeles\|Bike the beach path from Santa Monica to Venice\|title` | Bike the beach path from Santa Monica to Venice | 沿海滨步道从圣莫尼卡骑行到威尼斯海滩 |
| `idea\|los-angeles\|The Getty Center's gardens and galleries\|title` | The Getty Center's gardens and galleries | 盖蒂中心的花园和展厅 |
| `idea\|los-angeles\|The Getty Center's gardens and galleries\|note` | Views over the city | 可俯瞰全城 |
| `idea\|los-angeles\|Walk of Fame and the TCL Chinese Theatre\|title` | Walk of Fame and the TCL Chinese Theatre | 星光大道和 TCL 中国剧院 |
| `idea\|los-angeles\|LACMA's Urban Light and the La Brea Tar Pits\|title` | LACMA's Urban Light and the La Brea Tar Pits | 洛杉矶郡艺术博物馆的《城市之光》和拉布雷亚沥青坑 |
| `idea\|los-angeles\|LACMA's Urban Light and the La Brea Tar Pits\|note` | Side by side on Wilshire | 在威尔希尔大道上比邻 |
| `idea\|los-angeles\|Olvera Street and old El Pueblo\|title` | Olvera Street and old El Pueblo | 奥维拉街和洛杉矶老城 |
| `idea\|los-angeles\|Olvera Street and old El Pueblo\|note` | Where the city began in 1781 | 1781 年洛杉矶在此建城 |
| `idea\|los-angeles\|Walt Disney Concert Hall and The Broad\|title` | Walt Disney Concert Hall and The Broad | 华特·迪士尼音乐厅和布罗德博物馆 |
| `idea\|los-angeles\|Sun and surf at Malibu's Zuma Beach\|title` | Sun and surf at Malibu's Zuma Beach | 马里布祖玛海滩的阳光与冲浪 |
| `idea\|los-angeles\|Studio tour in Burbank or Universal City\|title` | Studio tour in Burbank or Universal City | 伯班克或环球城的影棚参观 |
| `idea\|los-angeles\|Sunset at the Santa Monica Pier\|title` | Sunset at the Santa Monica Pier | 在圣莫尼卡码头看日落 |
| `idea\|los-angeles\|Griffith Observatory's telescopes after dark\|title` | Griffith Observatory's telescopes after dark | 入夜后在格里菲斯天文台用望远镜观星 |
| `idea\|los-angeles\|Jazz or comedy on the Sunset Strip\|title` | Jazz or comedy on the Sunset Strip | 日落大道的爵士乐或喜剧表演 |
| `idea\|los-angeles\|Karaoke and late bars in Koreatown\|title` | Karaoke and late bars in Koreatown | 韩国城的 KTV 和深夜酒吧 |
| `idea\|los-angeles\|Egg-and-chorizo burritos from a taco truck\|title` | Egg-and-chorizo burritos from a taco truck | 塔可餐车的辣肠鸡蛋卷饼 |
| `idea\|los-angeles\|Pancakes at a classic Googie coffee shop\|note` | Space-age diners from the 1950s | 1950 年代的太空时代风格餐馆 |
| `idea\|los-angeles\|Avocado toast at a sidewalk café\|title` | Avocado toast at a sidewalk café | 街边咖啡馆的牛油果吐司 |
| `idea\|los-angeles\|Coffee and donuts at the Original Farmers Market\|title` | Coffee and donuts at the Original Farmers Market | 农夫市场的咖啡和甜甜圈 |
| `idea\|los-angeles\|Coffee and donuts at the Original Farmers Market\|note` | Open-air stalls since 1934 | 自 1934 年起的露天摊位 |
| `idea\|los-angeles\|Tacos from a street truck\|title` | Tacos from a street truck | 街头餐车的塔可 |
| `idea\|los-angeles\|Tacos from a street truck\|note` | Al pastor or carne asada | 牧羊人烤肉或炭烤牛肉 |
| `idea\|los-angeles\|Korean tacos from a food truck\|title` | Korean tacos from a food truck | 餐车上的韩式塔可 |
| `idea\|los-angeles\|Korean tacos from a food truck\|note` | LA's own fusion | 洛杉矶独创的融合风味 |
| `idea\|los-angeles\|Sushi at a strip-mall counter\|title` | Sushi at a strip-mall counter | 路边小商场里的寿司吧 |
| `idea\|los-angeles\|Sushi at a strip-mall counter\|note` | The best spots hide in plain sight | 好店往往不起眼 |
| `idea\|los-angeles\|Taco stalls at Grand Central Market\|title` | Taco stalls at Grand Central Market | 中央大市场的塔可摊 |
| `idea\|los-angeles\|Taco stalls at Grand Central Market\|note` | A downtown food hall since 1917 | 1917 年开业的市中心美食大厅 |
| `idea\|los-angeles\|French dip sandwiches downtown\|title` | French dip sandwiches downtown | 市中心的法式蘸汁三明治 |
| `idea\|los-angeles\|French dip sandwiches downtown\|note` | LA claims the invention | 洛杉矶自称发源地 |
| `idea\|los-angeles\|Thai food in Thai Town\|title` | Thai food in Thai Town | 泰国城的泰国菜 |
| `idea\|los-angeles\|Thai food in Thai Town\|note` | In East Hollywood | 位于东好莱坞 |
| `idea\|los-angeles\|Seafood at a Malibu beach shack\|title` | Seafood at a Malibu beach shack | 马里布海滩小屋的海鲜 |
| `idea\|los-angeles\|Mariscos and aguachile at a Mexican seafood spot\|title` | Mariscos and aguachile at a Mexican seafood spot | 墨西哥海鲜馆的海鲜和青柠辣汁虾 |
| `idea\|los-angeles\|Burgers and fries at a drive-in stand\|title` | Burgers and fries at a drive-in stand | 汽车餐厅的汉堡和薯条 |
| `idea\|los-angeles\|Plant-based bowls at a vegan spot\|title` | Plant-based bowls at a vegan spot | 纯素小馆的植物能量碗 |
| `idea\|los-angeles\|Korean barbecue in Koreatown\|title` | Korean barbecue in Koreatown | 韩国城的韩式烤肉 |
| `idea\|los-angeles\|Korean barbecue in Koreatown\|note` | Go with a group | 适合结伴前往 |
| `idea\|los-angeles\|Ramen in Little Tokyo\|title` | Ramen in Little Tokyo | 小东京的拉面 |
| `idea\|los-angeles\|Seafood by the beach in Santa Monica\|title` | Seafood by the beach in Santa Monica | 圣莫尼卡海边的海鲜 |
| `idea\|los-angeles\|Martinis and steaks at an old Hollywood grill\|title` | Martinis and steaks at an old Hollywood grill | 好莱坞老牌扒房的马天尼和牛排 |
| `idea\|paris\|Montmartre's quiet streets before the crowds\|title` | Montmartre's quiet streets before the crowds | 趁人潮未至漫步蒙马特的静谧街巷 |
| `idea\|paris\|Montmartre's quiet streets before the crowds\|note` | Sacré-Cœur at first light | 晨光中的圣心大教堂 |
| `idea\|paris\|The Louvre as it opens\|title` | The Louvre as it opens | 卢浮宫一开门就进馆 |
| `idea\|paris\|The Louvre as it opens\|note` | Start with the Denon wing | 从德农馆开始参观 |
| `idea\|paris\|Day trip to Versailles' palace and gardens\|title` | Day trip to Versailles' palace and gardens | 凡尔赛宫及花园一日游 |
| `idea\|paris\|Day trip to Versailles' palace and gardens\|note` | Go early | 早点出发 |
| `idea\|paris\|Sainte-Chapelle's stained glass\|title` | Sainte-Chapelle's stained glass | 圣礼拜堂的彩色玻璃窗 |
| `idea\|paris\|Musée d'Orsay's Impressionists\|title` | Musée d'Orsay's Impressionists | 奥赛博物馆的印象派名作 |
| `idea\|paris\|Monet's Water Lilies at the Orangerie\|title` | Monet's Water Lilies at the Orangerie | 橘园美术馆的莫奈《睡莲》 |
| `idea\|paris\|Monet's Water Lilies at the Orangerie\|note` | In the Tuileries Garden | 位于杜乐丽花园内 |
| `idea\|paris\|Notre-Dame Cathedral, restored and reopened\|title` | Notre-Dame Cathedral, restored and reopened | 修复后重新开放的巴黎圣母院 |
| `idea\|paris\|The Tuileries Garden to Place de la Concorde\|title` | The Tuileries Garden to Place de la Concorde | 从杜乐丽花园走到协和广场 |
| `idea\|paris\|Walk the Seine from Notre-Dame to the Eiffel Tower\|title` | Walk the Seine from Notre-Dame to the Eiffel Tower | 沿塞纳河从巴黎圣母院走到埃菲尔铁塔 |
| `idea\|paris\|Le Marais, falafel and the Place des Vosges\|title` | Le Marais, falafel and the Place des Vosges | 玛黑区、炸豆丸子和孚日广场 |
| `idea\|paris\|Arc de Triomphe and the Champs-Élysées\|title` | Arc de Triomphe and the Champs-Élysées | 凯旋门和香榭丽舍大街 |
| `idea\|paris\|Arc de Triomphe and the Champs-Élysées\|note` | Climb the arch for the view | 登上凯旋门赏景 |
| `idea\|paris\|Seine river cruise at dusk\|title` | Seine river cruise at dusk | 黄昏时乘船游塞纳河 |
| `idea\|paris\|The Eiffel Tower lit up from the Trocadéro\|title` | The Eiffel Tower lit up from the Trocadéro | 在特罗卡德罗广场看埃菲尔铁塔亮灯 |
| `idea\|paris\|Wine bar by the Canal Saint-Martin\|title` | Wine bar by the Canal Saint-Martin | 圣马丁运河边的葡萄酒吧 |
| `idea\|paris\|A cabaret show at the Moulin Rouge\|title` | A cabaret show at the Moulin Rouge | 红磨坊的歌舞表演 |
| `idea\|paris\|A cabaret show at the Moulin Rouge\|note` | Book ahead | 建议提前预订 |
| `idea\|paris\|Croissants and coffee at a corner bakery\|title` | Croissants and coffee at a corner bakery | 街角面包店的可颂和咖啡 |
| `idea\|paris\|A tartine and café crème at a zinc-bar café\|title` | A tartine and café crème at a zinc-bar café | 老式锌吧台咖啡馆的面包片和奶油咖啡 |
| `idea\|paris\|A tartine and café crème at a zinc-bar café\|note` | Bread, butter and jam | 面包配黄油和果酱 |
| `idea\|paris\|Crêpes from a street stand\|title` | Crêpes from a street stand | 街边摊的可丽饼 |
| `idea\|paris\|Crêpes from a street stand\|note` | Butter and sugar, or Nutella | 黄油加糖，或能多益酱 |
| `idea\|paris\|Coffee on a Saint-Germain café terrace\|title` | Coffee on a Saint-Germain café terrace | 在圣日耳曼的咖啡馆露台喝咖啡 |
| `idea\|paris\|Coffee on a Saint-Germain café terrace\|note` | Les Deux Magots or Café de Flore | 双叟咖啡馆或花神咖啡馆 |
| `idea\|paris\|Pastries at a Montmartre boulangerie\|title` | Pastries at a Montmartre boulangerie | 蒙马特面包店的糕点 |
| `idea\|paris\|A jambon-beurre from a boulangerie\|title` | A jambon-beurre from a boulangerie | 面包店的火腿黄油三明治 |
| `idea\|paris\|A jambon-beurre from a boulangerie\|note` | Ham and butter on a baguette | 法棍夹火腿和黄油 |
| `idea\|paris\|Croque monsieur at a neighborhood café\|title` | Croque monsieur at a neighborhood café | 街坊咖啡馆的法式火腿芝士吐司 |
| `idea\|paris\|The plat du jour at a brasserie\|title` | The plat du jour at a brasserie | 餐酒馆的今日特色菜 |
| `idea\|paris\|The plat du jour at a brasserie\|note` | The day's set dish | 每日一换的主菜 |
| `idea\|paris\|Steak frites at a Saint-Germain bistro\|title` | Steak frites at a Saint-Germain bistro | 圣日耳曼小酒馆的牛排配薯条 |
| `idea\|paris\|Picnic in the Luxembourg Gardens\|title` | Picnic in the Luxembourg Gardens | 在卢森堡公园野餐 |
| `idea\|paris\|Picnic in the Luxembourg Gardens\|note` | Cheese and a baguette from nearby shops | 在附近小店买奶酪和法棍 |
| `idea\|paris\|Hot chocolate and pastries at Angelina\|title` | Hot chocolate and pastries at Angelina | 安吉丽娜茶室的热巧克力和糕点 |
| `idea\|paris\|Hot chocolate and pastries at Angelina\|note` | On Rue de Rivoli since 1903 | 自 1903 年起开在里沃利街 |
| `idea\|paris\|Cafés and market stalls on Rue Cler\|note` | A market street near the tower | 铁塔附近的市集街 |
| `idea\|paris\|Duck confit at a classic bistro\|title` | Duck confit at a classic bistro | 经典小酒馆的油封鸭 |
| `idea\|paris\|Onion soup and oysters at a brasserie\|title` | Onion soup and oysters at a brasserie | 餐酒馆的洋葱汤和生蚝 |
| `idea\|paris\|Boeuf bourguignon at a neighborhood bistro\|title` | Boeuf bourguignon at a neighborhood bistro | 街坊小酒馆的勃艮第红酒炖牛肉 |
| `idea\|paris\|Bistros around the Palais-Royal\|title` | Bistros around the Palais-Royal | 皇家宫殿周边的小酒馆 |
| `idea\|paris\|Bistros around the Palais-Royal\|note` | Under the old arcades | 就在古老的拱廊下 |
| `idea\|paris\|Wine and small plates in the Marais\|title` | Wine and small plates in the Marais | 玛黑区的葡萄酒和小食 |
| `idea\|paris\|A bistro on Rue Saint-Dominique\|title` | A bistro on Rue Saint-Dominique | 圣多米尼克街的小酒馆 |
| `idea\|paris\|A bistro on Rue Saint-Dominique\|note` | A few streets from the tower | 离铁塔只隔几条街 |
| `idea\|london\|Thames path at sunrise by Tower Bridge\|title` | Thames path at sunrise by Tower Bridge | 日出时漫步伦敦塔桥边的泰晤士河步道 |
| `idea\|london\|Tower of London and the Crown Jewels\|title` | Tower of London and the Crown Jewels | 伦敦塔和王室珠宝 |
| `idea\|london\|British Museum and the Rosetta Stone\|title` | British Museum and the Rosetta Stone | 大英博物馆和罗塞塔石碑 |
| `idea\|london\|British Museum and the Rosetta Stone\|note` | Free to enter | 免费入场 |
| `idea\|london\|Changing of the Guard at Buckingham Palace\|title` | Changing of the Guard at Buckingham Palace | 白金汉宫卫兵换岗仪式 |
| `idea\|london\|Changing of the Guard at Buckingham Palace\|note` | Check which days it runs | 先查好哪几天举行 |
| `idea\|london\|Natural History Museum and the V&A\|title` | Natural History Museum and the V&A | 自然历史博物馆和维多利亚与阿尔伯特博物馆 |
| `idea\|london\|Natural History Museum and the V&A\|note` | Free, side by side | 都免费，而且挨在一起 |
| `idea\|london\|Covent Garden's piazza and street performers\|title` | Covent Garden's piazza and street performers | 考文特花园广场和街头艺人 |
| `idea\|london\|Westminster Abbey and Big Ben\|title` | Westminster Abbey and Big Ben | 威斯敏斯特教堂和大本钟 |
| `idea\|london\|Tate Modern and the Millennium Bridge\|title` | Tate Modern and the Millennium Bridge | 泰特现代美术馆和千禧桥 |
| `idea\|london\|The National Gallery and Trafalgar Square\|title` | The National Gallery and Trafalgar Square | 英国国家美术馆和特拉法加广场 |
| `idea\|london\|The National Gallery and Trafalgar Square\|note` | Free to enter | 免费入场 |
| `idea\|london\|Camden Market's food and stalls\|title` | Camden Market's food and stalls | 卡姆登市集的美食和摊位 |
| `idea\|london\|Afternoon tea at Fortnum & Mason\|title` | Afternoon tea at Fortnum & Mason | 福南梅森的下午茶 |
| `idea\|london\|Afternoon tea at Fortnum & Mason\|note` | Scones, clotted cream and jam | 司康饼、凝脂奶油和果酱 |
| `idea\|london\|Kew Gardens in spring bloom\|title` | Kew Gardens in spring bloom | 春日花开的邱园 |
| `idea\|london\|Sunset from Primrose Hill\|title` | Sunset from Primrose Hill | 在樱草山看日落 |
| `idea\|london\|The London Eye at dusk\|title` | The London Eye at dusk | 黄昏时乘坐伦敦眼 |
| `idea\|london\|A West End show\|title` | A West End show | 看一场西区演出 |
| `idea\|london\|Jazz in a Soho club\|title` | Jazz in a Soho club | 苏豪区俱乐部的爵士乐 |
| `idea\|london\|Jazz in a Soho club\|note` | Ronnie Scott's, open since 1959 | 罗尼·斯科特俱乐部，1959 年开业 |
| `idea\|london\|A full English at a neighborhood café\|title` | A full English at a neighborhood café | 街坊小馆的英式煎蛋培根拼盘 |
| `idea\|london\|A full English at a neighborhood café\|note` | Eggs, bacon, beans and toast | 鸡蛋、培根、焗豆和吐司 |
| `idea\|london\|A bacon butty and a mug of tea\|title` | A bacon butty and a mug of tea | 培根三明治配一大杯茶 |
| `idea\|london\|A flat white and a pastry at an independent café\|title` | A flat white and a pastry at an independent café | 独立咖啡馆的馥芮白和糕点 |
| `idea\|london\|Coffee and pastries at Borough Market\|title` | Coffee and pastries at Borough Market | 博罗市场的咖啡和糕点 |
| `idea\|london\|Fish and chips from a chippy\|title` | Fish and chips from a chippy | 地道小店的炸鱼薯条 |
| `idea\|london\|Fish and chips from a chippy\|note` | Salt and malt vinegar | 撒盐，淋麦芽醋 |
| `idea\|london\|A ploughman's plate at a pub\|title` | A ploughman's plate at a pub | 酒吧的农夫拼盘 |
| `idea\|london\|A ploughman's plate at a pub\|note` | Cheese, pickle and crusty bread | 奶酪、腌菜酱和脆皮面包 |
| `idea\|london\|Street food from a market stall\|title` | Street food from a market stall | 市集摊位的街头小吃 |
| `idea\|london\|A pint and a sandwich at a Whitehall pub\|title` | A pint and a sandwich at a Whitehall pub | 白厅酒吧的一品脱啤酒和三明治 |
| `idea\|london\|Dim sum in Chinatown\|title` | Dim sum in Chinatown | 唐人街的点心 |
| `idea\|london\|Dim sum in Chinatown\|note` | Off Leicester Square | 就在莱斯特广场旁 |
| `idea\|london\|A picnic in Hyde Park\|title` | A picnic in Hyde Park | 在海德公园野餐 |
| `idea\|london\|A picnic in Hyde Park\|note` | Pick up food from a nearby deli | 在附近熟食店买些吃的 |
| `idea\|london\|Curry at a curry house\|title` | Curry at a curry house | 印度咖喱馆的咖喱 |
| `idea\|london\|Curry at a curry house\|note` | Chicken tikka masala, a London classic | 马萨拉烤鸡咖喱，伦敦经典 |
| `idea\|london\|A roast at a traditional pub\|title` | A roast at a traditional pub | 传统酒吧的英式烤肉 |
| `idea\|london\|A roast at a traditional pub\|note` | Sundays, with Yorkshire pudding | 周日供应，配约克郡布丁 |
| `idea\|london\|Modern British cooking at a gastropub\|title` | Modern British cooking at a gastropub | 美食酒吧的现代英国菜 |
| `idea\|london\|Steak and ale pie in a Covent Garden pub\|title` | Steak and ale pie in a Covent Garden pub | 考文特花园酒吧的牛肉麦酒派 |
| `idea\|london\|Pre-theatre set menus in Soho\|title` | Pre-theatre set menus in Soho | 苏豪区的剧前套餐 |
| `idea\|london\|Pre-theatre set menus in Soho\|note` | Eat early before a show | 演出前早点吃 |
| `idea\|london\|Riverside restaurants on the South Bank\|title` | Riverside restaurants on the South Bank | 南岸的河畔餐厅 |
| `idea\|london\|Riverside restaurants on the South Bank\|note` | Views of St Paul's across the river | 隔河眺望圣保罗大教堂 |
| `idea\|dubai\|Sunrise drive to the desert dunes\|title` | Sunrise drive to the desert dunes | 日出时驱车前往沙漠沙丘 |
| `idea\|dubai\|Abra boat across Dubai Creek to the old souks\|title` | Abra boat across Dubai Creek to the old souks | 乘阿布拉船渡过迪拜河去老集市 |
| `idea\|dubai\|Gold and spice souks in Deira\|title` | Gold and spice souks in Deira | 德拉的黄金市场和香料市场 |
| `idea\|dubai\|Day trip to Abu Dhabi's Sheikh Zayed Grand Mosque\|title` | Day trip to Abu Dhabi's Sheikh Zayed Grand Mosque | 阿布扎比谢赫扎耶德大清真寺一日游 |
| `idea\|dubai\|Day trip to Abu Dhabi's Sheikh Zayed Grand Mosque\|note` | About 90 minutes by road | 车程约 90 分钟 |
| `idea\|dubai\|Al Fahidi's wind towers and old lanes\|title` | Al Fahidi's wind towers and old lanes | 法希迪老街区的风塔和小巷 |
| `idea\|dubai\|Jumeirah Mosque and Jumeirah Beach\|title` | Jumeirah Mosque and Jumeirah Beach | 朱美拉清真寺和朱美拉海滩 |
| `idea\|dubai\|The Dubai Frame's views of old and new Dubai\|title` | The Dubai Frame's views of old and new Dubai | 从迪拜相框眺望新旧迪拜 |
| `idea\|dubai\|Burj Khalifa's observation decks\|title` | Burj Khalifa's observation decks | 哈利法塔观景台 |
| `idea\|dubai\|Burj Khalifa's observation decks\|note` | Book a slot near sunset | 预订日落前后的时段 |
| `idea\|dubai\|Museum of the Future\|title` | Museum of the Future | 未来博物馆 |
| `idea\|dubai\|Kite Beach swim with Burj Al Arab views\|title` | Kite Beach swim with Burj Al Arab views | 在风筝海滩游泳，远眺阿拉伯塔酒店 |
| `idea\|dubai\|Dubai Fountain show below the Burj Khalifa\|title` | Dubai Fountain show below the Burj Khalifa | 哈利法塔下的迪拜音乐喷泉表演 |
| `idea\|dubai\|Dubai Marina's waterfront walk at night\|title` | Dubai Marina's waterfront walk at night | 夜游迪拜码头滨水步道 |
| `idea\|dubai\|Manakish from a Lebanese bakery\|title` | Manakish from a Lebanese bakery | 黎巴嫩面包房的马纳基什烤饼 |
| `idea\|dubai\|Manakish from a Lebanese bakery\|note` | Za'atar or cheese | 扎塔尔香料或奶酪口味 |
| `idea\|dubai\|Karak chai and paratha at a cafeteria\|title` | Karak chai and paratha at a cafeteria | 街边小食店的卡拉克奶茶和印度抛饼 |
| `idea\|dubai\|Ful medames and falafel at a Levantine café\|title` | Ful medames and falafel at a Levantine café | 黎凡特咖啡馆的炖蚕豆和炸豆丸子 |
| `idea\|dubai\|Emirati dishes at a café in Al Fahidi\|title` | Emirati dishes at a café in Al Fahidi | 法希迪咖啡馆的阿联酋菜 |
| `idea\|dubai\|Emirati dishes at a café in Al Fahidi\|note` | Try balaleet and chebab | 尝尝甜粉丝煎蛋和阿联酋煎饼 |
| `idea\|dubai\|Beachfront cafés in Jumeirah\|title` | Beachfront cafés in Jumeirah | 朱美拉的海滨咖啡馆 |
| `idea\|dubai\|Shawarma from a street-side stand\|title` | Shawarma from a street-side stand | 街边摊的沙威玛 |
| `idea\|dubai\|Chicken mandi at a Yemeni restaurant\|title` | Chicken mandi at a Yemeni restaurant | 也门餐馆的曼迪鸡饭 |
| `idea\|dubai\|Chicken mandi at a Yemeni restaurant\|note` | Rice cooked under the meat | 米饭在肉下方一起焖制 |
| `idea\|dubai\|Biryani at an Indian or Pakistani restaurant\|title` | Biryani at an Indian or Pakistani restaurant | 印度或巴基斯坦餐馆的比尔亚尼香饭 |
| `idea\|dubai\|Food courts and cafés in the Dubai Mall\|title` | Food courts and cafés in the Dubai Mall | 迪拜购物中心的美食广场和咖啡馆 |
| `idea\|dubai\|Food courts and cafés in the Dubai Mall\|note` | With views of the fountain | 可以看到音乐喷泉 |
| `idea\|dubai\|Grilled fish by the Deira fish market\|title` | Grilled fish by the Deira fish market | 德拉鱼市旁的烤鱼 |
| `idea\|dubai\|Food trucks and juice bars at Kite Beach\|title` | Food trucks and juice bars at Kite Beach | 风筝海滩的餐车和果汁吧 |
| `idea\|dubai\|Lebanese mezze and grills\|title` | Lebanese mezze and grills | 黎巴嫩开胃小菜和烤肉 |
| `idea\|dubai\|Persian kebabs and saffron rice\|title` | Persian kebabs and saffron rice | 波斯烤肉串和藏红花饭 |
| `idea\|dubai\|An Indian thali at a vegetarian restaurant\|title` | An Indian thali at a vegetarian restaurant | 素食餐馆的印度塔利拼盘 |
| `idea\|dubai\|Restaurants facing the Dubai Fountain\|title` | Restaurants facing the Dubai Fountain | 面朝迪拜音乐喷泉的餐厅 |
| `idea\|dubai\|Restaurants facing the Dubai Fountain\|note` | Book a terrace table | 预订露台座位 |
| `idea\|dubai\|Souk Madinat's canal-side restaurants\|title` | Souk Madinat's canal-side restaurants | 卓美亚古城市集的运河边餐厅 |
| `idea\|dubai\|Waterfront restaurants on the Marina Walk\|title` | Waterfront restaurants on the Marina Walk | 迪拜码头步道的滨水餐厅 |
| `idea\|dubai\|A desert camp feast under the stars\|title` | A desert camp feast under the stars | 星空下的沙漠营地盛宴 |
| `idea\|dubai\|A desert camp feast under the stars\|note` | Barbecue after a sunset dune drive | 日落冲沙后吃烧烤 |
| `idea\|tokyo\|Sunrise at Senso-ji, then Nakamise street\|title` | Sunrise at Senso-ji, then Nakamise street | 浅草寺看日出，再逛仲见世商店街 |
| `idea\|tokyo\|Sunrise at Senso-ji, then Nakamise street\|note` | Before the crowds | 赶在人潮之前 |
| `idea\|tokyo\|The tuna auction from Toyosu Market's gallery\|title` | The tuna auction from Toyosu Market's gallery | 在丰洲市场参观廊看金枪鱼拍卖 |
| `idea\|tokyo\|The tuna auction from Toyosu Market's gallery\|note` | Go very early | 一定要很早去 |
| `idea\|tokyo\|Meiji Shrine's forest paths\|title` | Meiji Shrine's forest paths | 明治神宫的林间小径 |
| `idea\|tokyo\|Day trip to Kamakura's Great Buddha\|title` | Day trip to Kamakura's Great Buddha | 镰仓大佛一日游 |
| `idea\|tokyo\|Day trip to Kamakura's Great Buddha\|note` | An hour by train | 乘电车约一小时 |
| `idea\|tokyo\|teamLab's digital art museum\|title` | teamLab's digital art museum | teamLab 数字艺术美术馆 |
| `idea\|tokyo\|Ueno Park and the Tokyo National Museum\|title` | Ueno Park and the Tokyo National Museum | 上野公园和东京国立博物馆 |
| `idea\|tokyo\|Hanami picnic in Shinjuku Gyoen\|title` | Hanami picnic in Shinjuku Gyoen | 在新宿御苑赏樱野餐 |
| `idea\|tokyo\|Harajuku's Takeshita Street and Omotesando\|title` | Harajuku's Takeshita Street and Omotesando | 原宿竹下通和表参道 |
| `idea\|tokyo\|Yanaka's old temples and alleys\|title` | Yanaka's old temples and alleys | 谷中的古寺和小巷 |
| `idea\|tokyo\|Yanaka's old temples and alleys\|note` | A short walk from Ueno Park | 从上野公园步行不远 |
| `idea\|tokyo\|Akihabara's arcades and electronics\|title` | Akihabara's arcades and electronics | 秋叶原的游戏厅和电器街 |
| `idea\|tokyo\|Kabuki at the Kabuki-za\|title` | Kabuki at the Kabuki-za | 在歌舞伎座看歌舞伎 |
| `idea\|tokyo\|Kabuki at the Kabuki-za\|note` | Single-act tickets are sold on the day | 单幕票当天发售 |
| `idea\|tokyo\|Autumn leaves in Rikugien Garden\|title` | Autumn leaves in Rikugien Garden | 六义园赏红叶 |
| `idea\|tokyo\|Shibuya Crossing at night from above\|title` | Shibuya Crossing at night from above | 夜晚从高处俯瞰涩谷十字路口 |
| `idea\|tokyo\|Night views from Tokyo Skytree\|title` | Night views from Tokyo Skytree | 东京晴空塔夜景 |
| `idea\|tokyo\|Night views from Tokyo Skytree\|note` | Across the river from Asakusa | 与浅草隔河相望 |
| `idea\|tokyo\|Golden Gai's tiny bars\|title` | Golden Gai's tiny bars | 黄金街的迷你小酒吧 |
| `idea\|tokyo\|Onigiri and coffee from a konbini\|title` | Onigiri and coffee from a konbini | 便利店的饭团和咖啡 |
| `idea\|tokyo\|Onigiri and coffee from a konbini\|note` | Convenience stores do it well | 日本便利店做得很地道 |
| `idea\|tokyo\|A Japanese set at a teishoku shop\|title` | A Japanese set at a teishoku shop | 定食屋的和式定食 |
| `idea\|tokyo\|A Japanese set at a teishoku shop\|note` | Grilled fish, rice and miso soup | 烤鱼、米饭和味噌汤 |
| `idea\|tokyo\|Thick toast and coffee at a kissaten\|note` | An old-style coffee house | 日本的老式咖啡馆 |
| `idea\|tokyo\|Sushi and tamagoyaki at Tsukiji Outer Market\|title` | Sushi and tamagoyaki at Tsukiji Outer Market | 筑地场外市场的寿司和玉子烧 |
| `idea\|tokyo\|Sushi and tamagoyaki at Tsukiji Outer Market\|note` | Go early | 早点去 |
| `idea\|tokyo\|Melon pan from a stand in Asakusa\|title` | Melon pan from a stand in Asakusa | 浅草小摊的蜜瓜包 |
| `idea\|tokyo\|Soba at a standing noodle counter\|title` | Soba at a standing noodle counter | 立食面馆的荞麦面 |
| `idea\|tokyo\|Tonkatsu at a counter restaurant\|title` | Tonkatsu at a counter restaurant | 吧台小馆的炸猪排 |
| `idea\|tokyo\|Tonkatsu at a counter restaurant\|note` | Breaded pork cutlet | 裹面包糠的炸猪排 |
| `idea\|tokyo\|Sushi at a conveyor-belt shop\|title` | Sushi at a conveyor-belt shop | 回转寿司店 |
| `idea\|tokyo\|Ramen in a Shinjuku side street\|title` | Ramen in a Shinjuku side street | 新宿小巷里的拉面 |
| `idea\|tokyo\|Tempura rice bowls in Asakusa\|title` | Tempura rice bowls in Asakusa | 浅草的天妇罗盖饭 |
| `idea\|tokyo\|Bento from a Shibuya department store food hall\|title` | Bento from a Shibuya department store food hall | 涩谷百货地下美食街的便当 |
| `idea\|tokyo\|Bento from a Shibuya department store food hall\|note` | In the basement floors | 在地下楼层 |
| `idea\|tokyo\|Sushi at a neighborhood counter\|title` | Sushi at a neighborhood counter | 街坊寿司店的吧台寿司 |
| `idea\|tokyo\|Sushi at a neighborhood counter\|note` | Ask for omakase | 可以点主厨发办 |
| `idea\|tokyo\|Izakaya plates and highballs\|title` | Izakaya plates and highballs | 居酒屋小菜和嗨棒 |
| `idea\|tokyo\|Izakaya plates and highballs\|note` | Small plates to share | 小份菜，适合分享 |
| `idea\|tokyo\|Okonomiyaki or monjayaki you grill yourself\|title` | Okonomiyaki or monjayaki you grill yourself | 自己动手煎的大阪烧或文字烧 |
| `idea\|tokyo\|Okonomiyaki or monjayaki you grill yourself\|note` | Monja is Tokyo's own | 文字烧是东京特色 |
| `idea\|tokyo\|Yakitori and beer under the Yurakucho tracks\|title` | Yakitori and beer under the Yurakucho tracks | 有乐町高架桥下的烤鸡串和啤酒 |
| `idea\|tokyo\|Shabu-shabu in Shinjuku\|title` | Shabu-shabu in Shinjuku | 新宿的日式涮锅 |
| `idea\|tokyo\|Shabu-shabu in Shinjuku\|note` | Thin beef swished in hot broth | 薄牛肉片在热汤里涮着吃 |
| `idea\|tokyo\|Sukiyaki in Asakusa\|title` | Sukiyaki in Asakusa | 浅草的寿喜烧 |
| `idea\|tokyo\|Sukiyaki in Asakusa\|note` | An old Tokyo favorite | 老东京的心头好 |
| `idea\|tokyo\|Wagyu yakiniku in Shibuya\|title` | Wagyu yakiniku in Shibuya | 涩谷的和牛烧肉 |
| `idea\|tokyo\|Wagyu yakiniku in Shibuya\|note` | Grilled at your table | 在桌边自己烤 |
| `idea\|kuala-lumpur\|Batu Caves before the heat\|title` | Batu Caves before the heat | 趁天还不热游黑风洞 |
| `idea\|kuala-lumpur\|Batu Caves before the heat\|note` | 272 rainbow steps | 272 级彩虹阶梯 |
| `idea\|kuala-lumpur\|KL Forest Eco Park's canopy walk\|title` | KL Forest Eco Park's canopy walk | 吉隆坡生态森林公园的树冠步道 |
| `idea\|kuala-lumpur\|Islamic Arts Museum Malaysia\|title` | Islamic Arts Museum Malaysia | 马来西亚伊斯兰艺术博物馆 |
| `idea\|kuala-lumpur\|The National Mosque, Masjid Negara\|title` | The National Mosque, Masjid Negara | 马来西亚国家清真寺 |
| `idea\|kuala-lumpur\|The National Mosque, Masjid Negara\|note` | Robes are lent at the door | 门口可借长袍 |
| `idea\|kuala-lumpur\|Merdeka Square's colonial buildings\|title` | Merdeka Square's colonial buildings | 独立广场的殖民时期建筑 |
| `idea\|kuala-lumpur\|Central Market's crafts and batik\|title` | Central Market's crafts and batik | 中央艺术坊的手工艺品和蜡染布 |
| `idea\|kuala-lumpur\|Central Market's crafts and batik\|note` | An art deco market hall | 装饰艺术风格的老市场 |
| `idea\|kuala-lumpur\|Petronas Towers' skybridge\|title` | Petronas Towers' skybridge | 吉隆坡石油双塔的空中天桥 |
| `idea\|kuala-lumpur\|KLCC Park and the aquarium next door\|title` | KLCC Park and the aquarium next door | 城中城公园和旁边的水族馆 |
| `idea\|kuala-lumpur\|Kampung Baru's wooden Malay houses\|title` | Kampung Baru's wooden Malay houses | 甘榜巴鲁的马来传统木屋 |
| `idea\|kuala-lumpur\|Kampung Baru's wooden Malay houses\|note` | With the towers behind them | 背后就是石油双塔 |
| `idea\|kuala-lumpur\|Thean Hou Temple's lanterns\|title` | Thean Hou Temple's lanterns | 天后宫的灯笼 |
| `idea\|kuala-lumpur\|Sunset from the KL Tower\|title` | Sunset from the KL Tower | 在吉隆坡塔看日落 |
| `idea\|kuala-lumpur\|Rooftop bar facing the Petronas Towers\|title` | Rooftop bar facing the Petronas Towers | 正对石油双塔的屋顶酒吧 |
| `idea\|kuala-lumpur\|Petaling Street's night market\|title` | Petaling Street's night market | 茨厂街夜市 |
| `idea\|kuala-lumpur\|Roti canai and teh tarik at a mamak stall\|title` | Roti canai and teh tarik at a mamak stall | 嘛嘛档的印度煎饼和拉茶 |
| `idea\|kuala-lumpur\|Roti canai and teh tarik at a mamak stall\|note` | Dip it in dhal curry | 蘸扁豆咖喱吃 |
| `idea\|kuala-lumpur\|Kaya toast and soft-boiled eggs at a kopitiam\|title` | Kaya toast and soft-boiled eggs at a kopitiam | 老式咖啡店的咖椰吐司和半熟蛋 |
| `idea\|kuala-lumpur\|Chee cheong fun from a hawker stall\|title` | Chee cheong fun from a hawker stall | 小贩摊的猪肠粉 |
| `idea\|kuala-lumpur\|Chee cheong fun from a hawker stall\|note` | Rice rolls with sweet sauce | 米浆卷淋甜酱 |
| `idea\|kuala-lumpur\|Thosai and coffee at an Indian café\|title` | Thosai and coffee at an Indian café | 印度咖啡馆的多萨饼和咖啡 |
| `idea\|kuala-lumpur\|Thosai and coffee at an Indian café\|note` | A crisp rice-and-lentil crêpe | 米和扁豆做的香脆薄饼 |
| `idea\|kuala-lumpur\|Dim sum at a Chinatown teahouse\|title` | Dim sum at a Chinatown teahouse | 唐人街茶楼的点心 |
| `idea\|kuala-lumpur\|Banana leaf rice at an Indian restaurant\|title` | Banana leaf rice at an Indian restaurant | 印度餐馆的蕉叶饭 |
| `idea\|kuala-lumpur\|Banana leaf rice at an Indian restaurant\|note` | Eat with your right hand | 用右手抓着吃 |
| `idea\|kuala-lumpur\|Char kway teow and chicken rice at a food court\|title` | Char kway teow and chicken rice at a food court | 美食广场的炒贵刁和鸡饭 |
| `idea\|kuala-lumpur\|Curry laksa at a hawker stall\|title` | Curry laksa at a hawker stall | 小贩摊的咖喱叻沙 |
| `idea\|kuala-lumpur\|Nasi lemak in Kampung Baru\|title` | Nasi lemak in Kampung Baru | 甘榜巴鲁的椰浆饭 |
| `idea\|kuala-lumpur\|Nasi lemak in Kampung Baru\|note` | Coconut rice, sambal and anchovies | 椰浆米饭、参巴辣酱和江鱼仔 |
| `idea\|kuala-lumpur\|The food court in Suria KLCC\|title` | The food court in Suria KLCC | 城中城阳光广场的美食广场 |
| `idea\|kuala-lumpur\|The food court in Suria KLCC\|note` | Under the Petronas Towers | 就在石油双塔下 |
| `idea\|kuala-lumpur\|Claypot chicken rice in Chinatown\|title` | Claypot chicken rice in Chinatown | 唐人街的瓦煲鸡饭 |
| `idea\|kuala-lumpur\|Vegetarian banana leaf meals by Batu Caves\|title` | Vegetarian banana leaf meals by Batu Caves | 黑风洞旁的素食蕉叶饭 |
| `idea\|kuala-lumpur\|Satay with peanut sauce at a hawker stall\|title` | Satay with peanut sauce at a hawker stall | 小贩摊的沙爹配花生酱 |
| `idea\|kuala-lumpur\|Tze char dishes at a Chinese coffee shop\|title` | Tze char dishes at a Chinese coffee shop | 华人咖啡店的煮炒小菜 |
| `idea\|kuala-lumpur\|Tze char dishes at a Chinese coffee shop\|note` | Stir-fries to share | 适合分享的小炒 |
| `idea\|kuala-lumpur\|Nasi kandar at an Indian Muslim restaurant\|title` | Nasi kandar at an Indian Muslim restaurant | 印度穆斯林餐馆的扁担饭 |
| `idea\|kuala-lumpur\|Nasi kandar at an Indian Muslim restaurant\|note` | Rice with mixed curries | 米饭配多种咖喱 |
| `idea\|kuala-lumpur\|Steamboat hot pot to share\|title` | Steamboat hot pot to share | 和朋友一起涮火锅 |
| `idea\|kuala-lumpur\|Grilled seafood and chicken wings on Jalan Alor\|title` | Grilled seafood and chicken wings on Jalan Alor | 亚罗街的烤海鲜和鸡翅 |
| `idea\|kuala-lumpur\|Restaurants facing KLCC Park's fountain\|title` | Restaurants facing KLCC Park's fountain | 面朝城中城公园喷泉的餐厅 |
| `idea\|kuala-lumpur\|Restaurants facing KLCC Park's fountain\|note` | The fountain shows at night | 夜晚有喷泉表演 |
| `idea\|istanbul\|The Blue Mosque at first light\|title` | The Blue Mosque at first light | 晨光中的蓝色清真寺 |
| `idea\|istanbul\|The Blue Mosque at first light\|note` | Outside prayer times | 避开礼拜时间 |
| `idea\|istanbul\|Hagia Sophia\|title` | Hagia Sophia | 圣索菲亚大教堂 |
| `idea\|istanbul\|Day trip to the Princes' Islands\|title` | Day trip to the Princes' Islands | 王子群岛一日游 |
| `idea\|istanbul\|Topkapı Palace and its harem\|title` | Topkapı Palace and its harem | 托普卡帕宫和后宫 |
| `idea\|istanbul\|The Basilica Cistern's columns underground\|title` | The Basilica Cistern's columns underground | 地下水宫的石柱林 |
| `idea\|istanbul\|Dolmabahçe Palace on the Bosphorus\|title` | Dolmabahçe Palace on the Bosphorus | 博斯普鲁斯海峡边的多尔玛巴赫切宫 |
| `idea\|istanbul\|Wander the Grand Bazaar's covered lanes\|title` | Wander the Grand Bazaar's covered lanes | 漫步大巴扎的有顶街巷 |
| `idea\|istanbul\|Spice Bazaar and the Süleymaniye Mosque\|title` | Spice Bazaar and the Süleymaniye Mosque | 香料市场和苏莱曼尼耶清真寺 |
| `idea\|istanbul\|Bosphorus ferry to the Asian side\|title` | Bosphorus ferry to the Asian side | 乘渡轮横渡博斯普鲁斯海峡到亚洲区 |
| `idea\|istanbul\|Kadıköy's market and seaside promenade\|title` | Kadıköy's market and seaside promenade | 卡德柯伊的市场和海滨步道 |
| `idea\|istanbul\|İstiklal Avenue and its old red tram\|title` | İstiklal Avenue and its old red tram | 独立大街和红色老电车 |
| `idea\|istanbul\|Tulips in Emirgan Park\|title` | Tulips in Emirgan Park | 埃米尔甘公园的郁金香 |
| `idea\|istanbul\|Sunset from Galata Tower\|title` | Sunset from Galata Tower | 在加拉塔塔看日落 |
| `idea\|istanbul\|A Bosphorus cruise at sunset\|title` | A Bosphorus cruise at sunset | 日落时乘船游博斯普鲁斯海峡 |
| `idea\|istanbul\|A Bosphorus cruise at sunset\|note` | Boats leave from Eminönü | 游船从埃米诺努出发 |
| `idea\|istanbul\|A whirling dervish ceremony in Sirkeci\|title` | A whirling dervish ceremony in Sirkeci | 锡尔凯吉的苏菲旋转舞仪式 |
| `idea\|istanbul\|Rooftop views over the Golden Horn\|title` | Rooftop views over the Golden Horn | 从屋顶俯瞰金角湾 |
| `idea\|istanbul\|A kahvaltı spread of cheeses, olives and eggs\|title` | A kahvaltı spread of cheeses, olives and eggs | 摆满奶酪、橄榄和鸡蛋的土耳其拼盘 |
| `idea\|istanbul\|A kahvaltı spread of cheeses, olives and eggs\|note` | Linger over endless tea | 一杯接一杯慢慢喝茶 |
| `idea\|istanbul\|Menemen at a neighborhood café\|title` | Menemen at a neighborhood café | 街坊咖啡馆的土耳其番茄炒蛋 |
| `idea\|istanbul\|Menemen at a neighborhood café\|note` | Eggs with tomatoes and peppers | 鸡蛋配番茄和青椒 |
| `idea\|istanbul\|Börek from a corner börekçi\|title` | Börek from a corner börekçi | 街角小店的土耳其千层馅饼 |
| `idea\|istanbul\|Börek from a corner börekçi\|note` | Flaky pastry with cheese or mince | 酥皮夹奶酪或肉末 |
| `idea\|istanbul\|Simit and tea on the Galata Bridge\|title` | Simit and tea on the Galata Bridge | 加拉塔大桥上的芝麻圈和红茶 |
| `idea\|istanbul\|The kahvaltı cafés on a Beşiktaş lane\|title` | The kahvaltı cafés on a Beşiktaş lane | 贝西克塔什小巷的土耳其传统咖啡馆 |
| `idea\|istanbul\|The kahvaltı cafés on a Beşiktaş lane\|note` | A whole street of them | 整条街都是 |
| `idea\|istanbul\|Döner from a street counter\|title` | Döner from a street counter | 街边档口的旋转烤肉 |
| `idea\|istanbul\|Lahmacun and pide at a pide salonu\|title` | Lahmacun and pide at a pide salonu | 土耳其饼店的肉末薄饼和船形比萨 |
| `idea\|istanbul\|Home-style dishes at an esnaf lokantası\|title` | Home-style dishes at an esnaf lokantası | 平民小馆的土耳其家常菜 |
| `idea\|istanbul\|Home-style dishes at an esnaf lokantası\|note` | Point at what you want | 想吃什么就指什么 |
| `idea\|istanbul\|Köfte at a Sultanahmet köfte house\|title` | Köfte at a Sultanahmet köfte house | 苏丹艾哈迈德老店的土耳其肉丸 |
| `idea\|istanbul\|Köfte at a Sultanahmet köfte house\|note` | With white bean salad | 配白豆沙拉 |
| `idea\|istanbul\|Fish sandwiches from the boats at Eminönü\|title` | Fish sandwiches from the boats at Eminönü | 埃米诺努渔船上的烤鱼三明治 |
| `idea\|istanbul\|Fish sandwiches from the boats at Eminönü\|note` | Balık ekmek by the Galata Bridge | 加拉塔大桥旁的鱼面包摊 |
| `idea\|istanbul\|Stews and rice at a Grand Bazaar lokanta\|title` | Stews and rice at a Grand Bazaar lokanta | 大巴扎小馆的炖菜和米饭 |
| `idea\|istanbul\|Stews and rice at a Grand Bazaar lokanta\|note` | Where the traders eat | 商贩们吃饭的地方 |
| `idea\|istanbul\|Kebabs at an ocakbaşı grill\|title` | Kebabs at an ocakbaşı grill | 围炉炭烤馆的烤肉串 |
| `idea\|istanbul\|Kebabs at an ocakbaşı grill\|note` | Sit by the fire | 坐在炉火边 |
| `idea\|istanbul\|Grilled fish at a fish restaurant\|title` | Grilled fish at a fish restaurant | 海鲜馆的烤鱼 |
| `idea\|istanbul\|Grilled fish at a fish restaurant\|note` | Ask what's in season | 问问当季有什么鱼 |
| `idea\|istanbul\|Mantı, Turkish dumplings with yogurt\|title` | Mantı, Turkish dumplings with yogurt | 土耳其小饺子曼特，配酸奶 |
| `idea\|istanbul\|Ottoman dishes on a Sultanahmet terrace\|title` | Ottoman dishes on a Sultanahmet terrace | 苏丹艾哈迈德露台上的奥斯曼菜 |
| `idea\|istanbul\|Ottoman dishes on a Sultanahmet terrace\|note` | Views of the Blue Mosque | 可以看到蓝色清真寺 |
| `idea\|istanbul\|Meze and rakı in Karaköy\|title` | Meze and rakı in Karaköy | 卡拉柯伊的开胃小菜和拉克酒 |
| `idea\|istanbul\|Meyhanes on Kadıköy's back streets\|title` | Meyhanes on Kadıköy's back streets | 卡德柯伊后街的土耳其小酒馆 |
| `idea\|singapore\|Singapore Botanic Gardens at sunrise\|title` | Singapore Botanic Gardens at sunrise | 日出时的新加坡植物园 |
| `idea\|singapore\|Singapore Botanic Gardens at sunrise\|note` | The orchid garden too | 还有国家胡姬花园 |
| `idea\|singapore\|Gardens by the Bay's Cloud Forest\|title` | Gardens by the Bay's Cloud Forest | 滨海湾花园的云雾林 |
| `idea\|singapore\|Chinatown's Buddha Tooth Relic Temple\|title` | Chinatown's Buddha Tooth Relic Temple | 牛车水的佛牙寺龙华院 |
| `idea\|singapore\|Little India's temples and spice shops\|title` | Little India's temples and spice shops | 小印度的寺庙和香料店 |
| `idea\|singapore\|The Peranakan Museum's beadwork and porcelain\|title` | The Peranakan Museum's beadwork and porcelain | 土生华人博物馆的珠绣和瓷器 |
| `idea\|singapore\|Marina Bay Sands SkyPark views\|title` | Marina Bay Sands SkyPark views | 滨海湾金沙空中花园观景 |
| `idea\|singapore\|National Gallery Singapore\|title` | National Gallery Singapore | 新加坡国家美术馆 |
| `idea\|singapore\|Sentosa's beaches and cable car\|title` | Sentosa's beaches and cable car | 圣淘沙的海滩和缆车 |
| `idea\|singapore\|East Coast Park by bike\|title` | East Coast Park by bike | 骑车游东海岸公园 |
| `idea\|singapore\|East Coast Park by bike\|note` | Rentals along the beach | 海滩沿线有租车点 |
| `idea\|singapore\|A Singapore Sling at Raffles Hotel\|title` | A Singapore Sling at Raffles Hotel | 在莱佛士酒店喝一杯新加坡司令 |
| `idea\|singapore\|A Singapore Sling at Raffles Hotel\|note` | Where it was first mixed | 这款鸡尾酒的诞生地 |
| `idea\|singapore\|Supertree light show at Gardens by the Bay\|title` | Supertree light show at Gardens by the Bay | 滨海湾花园的擎天大树灯光秀 |
| `idea\|singapore\|The Spectra light and water show on Marina Bay\|title` | The Spectra light and water show on Marina Bay | 滨海湾的光影水舞秀 |
| `idea\|singapore\|Clarke Quay's riverside bars\|title` | Clarke Quay's riverside bars | 克拉码头的河畔酒吧 |
| `idea\|singapore\|Night Safari at the zoo\|title` | Night Safari at the zoo | 万礼的夜间野生动物园 |
| `idea\|singapore\|Kaya toast and kopi at a kopitiam\|title` | Kaya toast and kopi at a kopitiam | 老式咖啡店的咖椰吐司和南洋咖啡 |
| `idea\|singapore\|Kaya toast and kopi at a kopitiam\|note` | With soft-boiled eggs | 配半熟蛋 |
| `idea\|singapore\|Roti prata at a hawker stall\|title` | Roti prata at a hawker stall | 小贩摊的印度煎饼 |
| `idea\|singapore\|Roti prata at a hawker stall\|note` | Dip it in curry | 蘸咖喱吃 |
| `idea\|singapore\|Fried carrot cake at a hawker centre\|title` | Fried carrot cake at a hawker centre | 小贩中心的炒萝卜糕 |
| `idea\|singapore\|Fried carrot cake at a hawker centre\|note` | Radish cake, not dessert | 是萝卜糕，不是甜点 |
| `idea\|singapore\|Dim sum in Chinatown\|title` | Dim sum in Chinatown | 牛车水的点心 |
| `idea\|singapore\|Thosai and teh tarik in Little India\|title` | Thosai and teh tarik in Little India | 小印度的多萨饼和拉茶 |
| `idea\|singapore\|Laksa at a hawker centre\|title` | Laksa at a hawker centre | 小贩中心的叻沙 |
| `idea\|singapore\|Char kway teow at a hawker stall\|title` | Char kway teow at a hawker stall | 小贩摊的炒贵刁 |
| `idea\|singapore\|Hokkien mee at a hawker centre\|title` | Hokkien mee at a hawker centre | 小贩中心的福建炒虾面 |
| `idea\|singapore\|Chicken rice at Maxwell Food Centre\|title` | Chicken rice at Maxwell Food Centre | 麦士威熟食中心的海南鸡饭 |
| `idea\|singapore\|Banana leaf curries in Little India\|title` | Banana leaf curries in Little India | 小印度的蕉叶咖喱饭 |
| `idea\|singapore\|Hawker stalls at Satay by the Bay\|note` | Inside Gardens by the Bay | 就在滨海湾花园内 |
| `idea\|singapore\|Zi char dishes at a coffee shop\|title` | Zi char dishes at a coffee shop | 咖啡店的煮炒菜肴 |
| `idea\|singapore\|Zi char dishes at a coffee shop\|note` | Stir-fries to share | 适合分享的小炒 |
| `idea\|singapore\|Bak kut teh, peppery pork rib soup\|title` | Bak kut teh, peppery pork rib soup | 肉骨茶，胡椒味浓的排骨汤 |
| `idea\|singapore\|Sambal stingray at a hawker centre\|title` | Sambal stingray at a hawker centre | 小贩中心的参巴魔鬼鱼 |
| `idea\|singapore\|Satay stalls outside Lau Pa Sat\|title` | Satay stalls outside Lau Pa Sat | 老巴刹外的沙爹摊 |
| `idea\|singapore\|Satay stalls outside Lau Pa Sat\|note` | The street fills with grills at night | 入夜后整条街摆满烤炉 |
| `idea\|singapore\|Chili crab at East Coast Seafood Centre\|title` | Chili crab at East Coast Seafood Centre | 东海岸海鲜中心的辣椒螃蟹 |
| `idea\|singapore\|Chili crab at East Coast Seafood Centre\|note` | Order buns for the sauce | 点些小馒头蘸酱汁 |
| `idea\|singapore\|Fish head curry in Little India\|title` | Fish head curry in Little India | 小印度的咖喱鱼头 |
| `idea\|singapore\|Riverside restaurants at Clarke Quay\|title` | Riverside restaurants at Clarke Quay | 克拉码头的河畔餐厅 |
| `idea\|chicago\|Lakefront Trail at sunrise\|title` | Lakefront Trail at sunrise | 日出时走湖滨步道 |
| `idea\|chicago\|Lakefront Trail at sunrise\|note` | From North Avenue Beach | 从北大道海滩出发 |
| `idea\|chicago\|Art Institute of Chicago\|title` | Art Institute of Chicago | 芝加哥艺术博物馆 |
| `idea\|chicago\|Lincoln Park Zoo\|title` | Lincoln Park Zoo | 林肯公园动物园 |
| `idea\|chicago\|Lincoln Park Zoo\|note` | Free to enter | 免费入园 |
| `idea\|chicago\|Architecture river cruise\|title` | Architecture river cruise | 芝加哥河建筑游船 |
| `idea\|chicago\|Millennium Park and Cloud Gate\|title` | Millennium Park and Cloud Gate | 千禧公园和云门 |
| `idea\|chicago\|The Chicago Riverwalk\|title` | The Chicago Riverwalk | 芝加哥河滨步道 |
| `idea\|chicago\|Navy Pier and the lakefront\|title` | Navy Pier and the lakefront | 海军码头和湖滨 |
| `idea\|chicago\|Field Museum and the Museum Campus\|title` | Field Museum and the Museum Campus | 菲尔德自然史博物馆和博物馆园区 |
| `idea\|chicago\|Skydeck's glass ledge at Willis Tower\|title` | Skydeck's glass ledge at Willis Tower | 威利斯大厦天空观景台的玻璃悬台 |
| `idea\|chicago\|Fulton Market's old warehouse streets\|title` | Fulton Market's old warehouse streets | 富尔顿市场的老仓库街区 |
| `idea\|chicago\|Fulton Market's old warehouse streets\|note` | Now galleries, shops and bars | 如今满是画廊、商店和酒吧 |
| `idea\|chicago\|A Cubs game at Wrigley Field\|title` | A Cubs game at Wrigley Field | 在瑞格利球场看小熊队比赛 |
| `idea\|chicago\|Sunset from 360 Chicago\|title` | Sunset from 360 Chicago | 在芝加哥 360 观景台看日落 |
| `idea\|chicago\|A show in the Loop's Theatre District\|title` | A show in the Loop's Theatre District | 在卢普区剧院区看演出 |
| `idea\|chicago\|Buckingham Fountain's evening light show\|title` | Buckingham Fountain's evening light show | 白金汉喷泉的夜间灯光秀 |
| `idea\|chicago\|Blues or jazz at a club\|title` | Blues or jazz at a club | 俱乐部里的蓝调或爵士乐 |
| `idea\|chicago\|Coffee and a pastry at a neighborhood café\|title` | Coffee and a pastry at a neighborhood café | 街坊咖啡馆的咖啡和糕点 |
| `idea\|chicago\|A skillet of eggs and potatoes at a diner\|title` | A skillet of eggs and potatoes at a diner | 美式小馆的铁锅鸡蛋土豆 |
| `idea\|chicago\|Pączki from a Polish bakery\|note` | Filled doughnuts | 里面带夹馅 |
| `idea\|chicago\|Pancakes at a classic Loop diner\|title` | Pancakes at a classic Loop diner | 卢普区经典老店的松饼 |
| `idea\|chicago\|Pancakes at a classic Loop diner\|note` | An old-school counter | 老派的吧台座 |
| `idea\|chicago\|Cafés along Lincoln Park's leafy streets\|title` | Cafés along Lincoln Park's leafy streets | 林肯公园林荫街道上的咖啡馆 |
| `idea\|chicago\|Deep-dish pizza at a Chicago pizzeria\|title` | Deep-dish pizza at a Chicago pizzeria | 芝加哥比萨店的深盘比萨 |
| `idea\|chicago\|Deep-dish pizza at a Chicago pizzeria\|note` | Allow 45 minutes to bake | 烤制需要约 45 分钟 |
| `idea\|chicago\|An Italian beef sandwich, dipped\|title` | An Italian beef sandwich, dipped | 蘸汁意式牛肉三明治 |
| `idea\|chicago\|An Italian beef sandwich, dipped\|note` | Ask for hot giardiniera | 加一份辣味意式腌菜 |
| `idea\|chicago\|A Chicago-style hot dog\|title` | A Chicago-style hot dog | 芝加哥式热狗 |
| `idea\|chicago\|A Chicago-style hot dog\|note` | No ketchup | 不加番茄酱 |
| `idea\|chicago\|Tacos at a Mexican taquería\|title` | Tacos at a Mexican taquería | 墨西哥塔可店的塔可 |
| `idea\|chicago\|Cafés along the Chicago Riverwalk\|title` | Cafés along the Chicago Riverwalk | 芝加哥河滨步道的咖啡馆 |
| `idea\|chicago\|Food stalls on Navy Pier\|title` | Food stalls on Navy Pier | 海军码头的小吃摊 |
| `idea\|chicago\|Tavern-style thin-crust pizza\|title` | Tavern-style thin-crust pizza | 酒馆风格的薄底比萨 |
| `idea\|chicago\|Tavern-style thin-crust pizza\|note` | Cut in squares | 切成小方块 |
| `idea\|chicago\|Pierogi and kielbasa at a Polish restaurant\|title` | Pierogi and kielbasa at a Polish restaurant | 波兰餐馆的饺子和熏肠 |
| `idea\|chicago\|Smoked ribs at a barbecue joint\|title` | Smoked ribs at a barbecue joint | 烧烤店的烟熏肋排 |
| `idea\|chicago\|Steaks at a classic Chicago steakhouse\|title` | Steaks at a classic Chicago steakhouse | 芝加哥经典牛排馆的牛排 |
| `idea\|chicago\|Restaurants on the West Loop's Randolph Street\|title` | Restaurants on the West Loop's Randolph Street | 西卢普区伦道夫街的餐厅 |
| `idea\|chicago\|Restaurants on the West Loop's Randolph Street\|note` | Book ahead | 建议提前预订 |
| `idea\|chicago\|Gastropubs in Lincoln Park\|title` | Gastropubs in Lincoln Park | 林肯公园的美食酒吧 |
| `idea\|beijing\|Tai chi in the Temple of Heaven's park\|title` | Tai chi in the Temple of Heaven's park | 在天坛公园打太极 |
| `idea\|beijing\|The Forbidden City\|title` | The Forbidden City | 故宫 |
| `idea\|beijing\|The Forbidden City\|note` | Enter by the Meridian Gate | 从午门进入 |
| `idea\|beijing\|Lama Temple's incense and prayer halls\|title` | Lama Temple's incense and prayer halls | 雍和宫的香火和佛殿 |
| `idea\|beijing\|Day trip to the Great Wall at Mutianyu\|title` | Day trip to the Great Wall at Mutianyu | 慕田峪长城一日游 |
| `idea\|beijing\|Tiananmen Square\|title` | Tiananmen Square | 天安门广场 |
| `idea\|beijing\|The National Museum of China\|title` | The National Museum of China | 中国国家博物馆 |
| `idea\|beijing\|The National Museum of China\|note` | Bring your passport | 记得带护照 |
| `idea\|beijing\|A hutong walk around Nanluoguxiang\|title` | A hutong walk around Nanluoguxiang | 漫步南锣鼓巷周边胡同 |
| `idea\|beijing\|Jingshan Park's view over the palace roofs\|title` | Jingshan Park's view over the palace roofs | 在景山公园俯瞰故宫屋顶 |
| `idea\|beijing\|Summer Palace and Kunming Lake\|title` | Summer Palace and Kunming Lake | 颐和园和昆明湖 |
| `idea\|beijing\|798 Art District's galleries\|title` | 798 Art District's galleries | 798 艺术区的画廊 |
| `idea\|beijing\|The Drum and Bell Towers\|title` | The Drum and Bell Towers | 钟鼓楼 |
| `idea\|beijing\|Houhai Lake at dusk\|title` | Houhai Lake at dusk | 黄昏时的后海 |
| `idea\|beijing\|Qianmen Street's lanterns at dusk\|title` | Qianmen Street's lanterns at dusk | 黄昏时前门大街的灯笼 |
| `idea\|beijing\|Qianmen Street's lanterns at dusk\|note` | South of Tiananmen Square | 在天安门广场南边 |
| `idea\|beijing\|Wangfujing's night food street\|title` | Wangfujing's night food street | 王府井的夜市小吃街 |
| `idea\|beijing\|Jianbing from a street stall\|title` | Jianbing from a street stall | 路边摊的煎饼果子 |
| `idea\|beijing\|Jianbing from a street stall\|note` | A crêpe with egg and a crisp cracker | 薄饼摊鸡蛋，裹上薄脆 |
| `idea\|beijing\|Baozi and soy milk at a bun shop\|title` | Baozi and soy milk at a bun shop | 包子铺的包子和豆浆 |
| `idea\|beijing\|Congee with youtiao, fried dough sticks\|title` | Congee with youtiao, fried dough sticks | 热粥配油条 |
| `idea\|beijing\|Steamed buns at a hutong snack shop\|title` | Steamed buns at a hutong snack shop | 胡同小吃店的热包子 |
| `idea\|beijing\|Zhajiangmian, Beijing's soybean-paste noodles\|title` | Zhajiangmian, Beijing's soybean-paste noodles | 老北京炸酱面 |
| `idea\|beijing\|Jiaozi at a dumpling house\|title` | Jiaozi at a dumpling house | 饺子馆里的饺子 |
| `idea\|beijing\|Jiaozi at a dumpling house\|note` | Ordered by weight | 按两点单 |
| `idea\|beijing\|Hand-pulled noodles at a Lanzhou noodle shop\|title` | Hand-pulled noodles at a Lanzhou noodle shop | 兰州拉面馆的手工拉面 |
| `idea\|beijing\|Noodles in the hutongs near Nanluoguxiang\|title` | Noodles in the hutongs near Nanluoguxiang | 南锣鼓巷周边胡同里的面馆 |
| `idea\|beijing\|Noodles in the hutongs near Nanluoguxiang\|note` | Courtyard restaurants off the lanes | 小巷深处的四合院餐馆 |
| `idea\|beijing\|Old snack shops on Qianmen Street\|title` | Old snack shops on Qianmen Street | 前门大街的老字号小吃店 |
| `idea\|beijing\|Cafés in the 798 Art District\|title` | Cafés in the 798 Art District | 798 艺术区的咖啡馆 |
| `idea\|beijing\|Peking duck at a roast duck restaurant\|title` | Peking duck at a roast duck restaurant | 烤鸭店的北京烤鸭 |
| `idea\|beijing\|Peking duck at a roast duck restaurant\|note` | Carved at the table | 师傅在桌边现场片鸭 |
| `idea\|beijing\|Mongolian hot pot with sliced lamb\|title` | Mongolian hot pot with sliced lamb | 老北京涮羊肉 |
| `idea\|beijing\|Mongolian hot pot with sliced lamb\|note` | Copper pots, old Beijing style | 铜锅炭火，老北京吃法 |
| `idea\|beijing\|Lamb skewers at a night stall\|title` | Lamb skewers at a night stall | 夜市摊的羊肉串 |
| `idea\|beijing\|Lamb skewers at a night stall\|note` | With cumin and chili | 撒上孜然和辣椒 |
| `idea\|beijing\|Old Beijing dishes on Qianmen Street\|title` | Old Beijing dishes on Qianmen Street | 前门大街的老北京菜 |
| `idea\|beijing\|Lakeside restaurants at Houhai\|title` | Lakeside restaurants at Houhai | 后海的湖畔餐厅 |
| `idea\|beijing\|Spicy crayfish on Gui Jie\|title` | Spicy crayfish on Gui Jie | 簋街的麻辣小龙虾 |
| `idea\|beijing\|Spicy crayfish on Gui Jie\|note` | A street of red lanterns | 一条挂满红灯笼的街 |
| `idea\|amsterdam\|Canal walk at dawn along the Prinsengracht\|title` | Canal walk at dawn along the Prinsengracht | 黎明时沿王子运河漫步 |
| `idea\|amsterdam\|Rijksmuseum's Dutch masters\|title` | Rijksmuseum's Dutch masters | 荷兰国家博物馆的大师名作 |
| `idea\|amsterdam\|Bike through the Vondelpark\|title` | Bike through the Vondelpark | 骑车穿过冯德尔公园 |
| `idea\|amsterdam\|Keukenhof's tulip fields\|title` | Keukenhof's tulip fields | 库肯霍夫的郁金香花海 |
| `idea\|amsterdam\|Keukenhof's tulip fields\|note` | Buses from Schiphol and Leiden | 史基浦机场和莱顿有巴士直达 |
| `idea\|amsterdam\|Van Gogh Museum\|title` | Van Gogh Museum | 梵高博物馆 |
| `idea\|amsterdam\|Van Gogh Museum\|note` | Book ahead | 建议提前预订 |
| `idea\|amsterdam\|Anne Frank House\|title` | Anne Frank House | 安妮之家 |
| `idea\|amsterdam\|Anne Frank House\|note` | Tickets go fast | 门票很快售罄 |
| `idea\|amsterdam\|Dam Square and the Royal Palace\|title` | Dam Square and the Royal Palace | 水坝广场和王宫 |
| `idea\|amsterdam\|Albert Cuyp Market's stalls\|title` | Albert Cuyp Market's stalls | 阿尔伯特·奎普市场的摊位 |
| `idea\|amsterdam\|Albert Cuyp Market's stalls\|note` | Fresh stroopwafels | 有现做的焦糖华夫饼 |
| `idea\|amsterdam\|De Hallen's shops and the Ten Katemarkt\|note` | Next to the Foodhallen | 就在美食大厅旁边 |
| `idea\|amsterdam\|The Jordaan's lanes and brown cafés\|title` | The Jordaan's lanes and brown cafés | 约丹区的小巷和棕色咖啡馆 |
| `idea\|amsterdam\|Canal cruise from Centraal\|title` | Canal cruise from Centraal | 从中央车站出发的运河游船 |
| `idea\|amsterdam\|Sunset from the A'DAM Lookout\|title` | Sunset from the A'DAM Lookout | 在 A'DAM 观景台看日落 |
| `idea\|amsterdam\|Hagelslag on buttered bread at a café\|title` | Hagelslag on buttered bread at a café | 咖啡馆的黄油面包配巧克力米 |
| `idea\|amsterdam\|Hagelslag on buttered bread at a café\|note` | Chocolate sprinkles, very Dutch | 撒上巧克力米，很荷兰 |
| `idea\|amsterdam\|Coffee and a warm stroopwafel\|title` | Coffee and a warm stroopwafel | 咖啡配热乎乎的焦糖华夫饼 |
| `idea\|amsterdam\|An uitsmijter at a café\|title` | An uitsmijter at a café | 咖啡馆的荷式煎蛋面包 |
| `idea\|amsterdam\|An uitsmijter at a café\|note` | Fried eggs on bread with ham | 面包上铺火腿和煎蛋 |
| `idea\|amsterdam\|Appeltaart at a Jordaan café\|title` | Appeltaart at a Jordaan café | 约丹区咖啡馆的荷兰苹果派 |
| `idea\|amsterdam\|Appeltaart at a Jordaan café\|note` | With whipped cream | 配鲜奶油 |
| `idea\|amsterdam\|Herring from a street stand\|title` | Herring from a street stand | 街边摊的荷兰鲱鱼 |
| `idea\|amsterdam\|Herring from a street stand\|note` | Raw, with onions and pickles | 生吃，配洋葱和酸黄瓜 |
| `idea\|amsterdam\|A broodje kroket from a snack bar\|title` | A broodje kroket from a snack bar | 小吃店的可乐饼小面包 |
| `idea\|amsterdam\|A broodje kroket from a snack bar\|note` | A croquette on a bun with mustard | 小面包夹可乐饼，配芥末酱 |
| `idea\|amsterdam\|Pancakes at a pannenkoekenhuis\|title` | Pancakes at a pannenkoekenhuis | 荷兰煎饼屋的大煎饼 |
| `idea\|amsterdam\|Pancakes at a pannenkoekenhuis\|note` | Plate-sized, sweet or savory | 盘子大小，有甜有咸 |
| `idea\|amsterdam\|Food stalls at the Foodhallen\|title` | Food stalls at the Foodhallen | 美食大厅的小吃摊 |
| `idea\|amsterdam\|Food stalls at the Foodhallen\|note` | In an old tram depot | 由老电车车库改建 |
| `idea\|amsterdam\|Cafés around Museumplein\|title` | Cafés around Museumplein | 博物馆广场周边的咖啡馆 |
| `idea\|amsterdam\|Broodjes at a Jordaan brown café\|title` | Broodjes at a Jordaan brown café | 约丹区棕色咖啡馆的小面包三明治 |
| `idea\|amsterdam\|Fries with mayo from a frites stand in Centrum\|title` | Fries with mayo from a frites stand in Centrum | 中心区薯条摊的薯条配蛋黄酱 |
| `idea\|amsterdam\|Indonesian rijsttafel, a feast of small dishes\|title` | Indonesian rijsttafel, a feast of small dishes | 印尼米桌，满满一桌小菜 |
| `idea\|amsterdam\|Indonesian rijsttafel, a feast of small dishes\|note` | Order it for two or more | 适合两人或以上点 |
| `idea\|amsterdam\|Stamppot and sausage at a Dutch restaurant\|title` | Stamppot and sausage at a Dutch restaurant | 荷兰餐馆的土豆泥配香肠 |
| `idea\|amsterdam\|Stamppot and sausage at a Dutch restaurant\|note` | Mash with kale, best in winter | 羽衣甘蓝拌土豆泥，冬天吃最好 |
| `idea\|amsterdam\|Surinamese roti with chicken curry\|title` | Surinamese roti with chicken curry | 苏里南薄饼配咖喱鸡 |
| `idea\|amsterdam\|Canal-side restaurants in the Jordaan\|title` | Canal-side restaurants in the Jordaan | 约丹区的运河边餐厅 |
| `idea\|amsterdam\|Dim sum on the Zeedijk\|note` | Amsterdam's small Chinatown | 阿姆斯特丹的小唐人街 |
| `idea\|amsterdam\|Restaurants in De Pijp\|title` | Restaurants in De Pijp | 德派普的餐厅 |
| `idea\|amsterdam\|Restaurants in De Pijp\|note` | Every cuisine on a few streets | 几条街汇聚各国美食 |
| `idea\|amsterdam\|Bistros around the Concertgebouw\|title` | Bistros around the Concertgebouw | 皇家音乐厅周边的小酒馆 |
| `idea\|atlanta\|Martin Luther King Jr. National Historical Park\|title` | Martin Luther King Jr. National Historical Park | 马丁·路德·金国家历史公园 |
| `idea\|atlanta\|Sweet Auburn Curb Market's stalls\|title` | Sweet Auburn Curb Market's stalls | 甜蜜奥本路边市场的摊位 |
| `idea\|atlanta\|Sweet Auburn Curb Market's stalls\|note` | A city market since 1918 | 自 1918 年起的市营市场 |
| `idea\|atlanta\|Day trip to Stone Mountain Park\|title` | Day trip to Stone Mountain Park | 石山公园一日游 |
| `idea\|atlanta\|Day trip to Stone Mountain Park\|note` | A granite dome with a summit trail | 花岗岩穹丘，有步道通往山顶 |
| `idea\|atlanta\|Georgia Aquarium\|title` | Georgia Aquarium | 佐治亚水族馆 |
| `idea\|atlanta\|World of Coca-Cola\|title` | World of Coca-Cola | 可口可乐世界 |
| `idea\|atlanta\|Centennial Olympic Park\|title` | Centennial Olympic Park | 百年奥林匹克公园 |
| `idea\|atlanta\|Atlanta Botanical Garden\|title` | Atlanta Botanical Garden | 亚特兰大植物园 |
| `idea\|atlanta\|Center for Civil and Human Rights\|title` | Center for Civil and Human Rights | 国家民权与人权中心 |
| `idea\|atlanta\|High Museum of Art\|title` | High Museum of Art | 高等艺术博物馆 |
| `idea\|atlanta\|Piedmont Park's lawns and lake\|title` | Piedmont Park's lawns and lake | 皮德蒙特公园的草坪和湖泊 |
| `idea\|atlanta\|Sunset from the Ponce City Market rooftop\|title` | Sunset from the Ponce City Market rooftop | 在庞塞城市市场屋顶看日落 |
| `idea\|atlanta\|A show at the Fox Theatre\|title` | A show at the Fox Theatre | 在福克斯剧院看演出 |
| `idea\|atlanta\|A show at the Fox Theatre\|note` | A 1929 movie palace | 1929 年建成的电影宫殿 |
| `idea\|atlanta\|Live music in Little Five Points\|title` | Live music in Little Five Points | 小五点区的现场音乐 |
| `idea\|atlanta\|Bars along Edgewood Avenue\|title` | Bars along Edgewood Avenue | 埃奇伍德大道的酒吧 |
| `idea\|atlanta\|Biscuits and gravy at a Southern café\|title` | Biscuits and gravy at a Southern café | 南方小馆的美式司康配肉汁酱 |
| `idea\|atlanta\|Chicken and waffles at a soul food spot\|title` | Chicken and waffles at a soul food spot | 灵魂料理馆的炸鸡配华夫饼 |
| `idea\|atlanta\|Shrimp and grits at a diner\|title` | Shrimp and grits at a diner | 美式小馆的鲜虾玉米粥 |
| `idea\|atlanta\|Waffles at a Waffle House\|title` | Waffles at a Waffle House | 华夫饼屋的华夫饼 |
| `idea\|atlanta\|Waffles at a Waffle House\|note` | Born near Atlanta in 1955 | 1955 年诞生于亚特兰大附近 |
| `idea\|atlanta\|Coffee and a pastry on the BeltLine\|title` | Coffee and a pastry on the BeltLine | 环城绿道上的咖啡和糕点 |
| `idea\|atlanta\|Coffee and a pastry on the BeltLine\|note` | Cafés along the Eastside Trail | 东段步道沿线的咖啡馆 |
| `idea\|atlanta\|A meat-and-three plate at a Southern diner\|title` | A meat-and-three plate at a Southern diner | 南方小馆的一荤三素拼盘 |
| `idea\|atlanta\|A meat-and-three plate at a Southern diner\|note` | Pick three sides | 自选三样配菜 |
| `idea\|atlanta\|Pulled pork at a barbecue joint\|title` | Pulled pork at a barbecue joint | 烧烤店的手撕猪肉 |
| `idea\|atlanta\|Lemon pepper wings\|title` | Lemon pepper wings | 柠檬胡椒鸡翅 |
| `idea\|atlanta\|Lemon pepper wings\|note` | An Atlanta favorite | 亚特兰大人的最爱 |
| `idea\|atlanta\|Food hall stalls at Ponce City Market\|title` | Food hall stalls at Ponce City Market | 庞塞城市市场的美食大厅 |
| `idea\|atlanta\|Chili dogs at The Varsity\|note` | A drive-in since 1928 | 1928 年开业的汽车餐厅 |
| `idea\|atlanta\|Food trucks and cafés by Centennial Olympic Park\|title` | Food trucks and cafés by Centennial Olympic Park | 百年奥林匹克公园旁的餐车和咖啡馆 |
| `idea\|atlanta\|Southern fried chicken with collards\|title` | Southern fried chicken with collards | 南方炸鸡配羽衣甘蓝 |
| `idea\|atlanta\|Southern fried chicken with collards\|note` | Mac and cheese on the side | 配一份芝士通心粉 |
| `idea\|atlanta\|Catfish and hushpuppies at a fish house\|title` | Catfish and hushpuppies at a fish house | 炸鱼馆的鲶鱼和炸玉米球 |
| `idea\|atlanta\|Southern small plates at a farm-to-table spot\|title` | Southern small plates at a farm-to-table spot | 农场直供餐厅的南方小盘菜 |
| `idea\|atlanta\|Soul food in Sweet Auburn\|title` | Soul food in Sweet Auburn | 甜蜜奥本的灵魂料理 |
| `idea\|atlanta\|Soul food in Sweet Auburn\|note` | Try the smothered pork chops | 试试酱汁焖猪排 |
| `idea\|atlanta\|Restaurants around Centennial Olympic Park\|title` | Restaurants around Centennial Olympic Park | 百年奥林匹克公园周边的餐厅 |
| `idea\|atlanta\|Restaurants on Midtown's Peachtree Street\|title` | Restaurants on Midtown's Peachtree Street | 中城桃树街的餐厅 |
| `idea\|atlanta\|Burgers and pubs in Little Five Points\|title` | Burgers and pubs in Little Five Points | 小五点区的汉堡和酒吧 |
| `idea\|dallas-fort-worth\|Sunrise walk around White Rock Lake\|title` | Sunrise walk around White Rock Lake | 日出时绕白石湖散步 |
| `idea\|dallas-fort-worth\|The Sixth Floor Museum at Dealey Plaza\|title` | The Sixth Floor Museum at Dealey Plaza | 迪利广场的六楼博物馆 |
| `idea\|dallas-fort-worth\|Fort Worth Stockyards' cattle drive\|title` | Fort Worth Stockyards' cattle drive | 沃思堡牲畜交易场的赶牛表演 |
| `idea\|dallas-fort-worth\|Dallas Arboretum\|title` | Dallas Arboretum | 达拉斯植物园 |
| `idea\|dallas-fort-worth\|Dallas Arboretum\|note` | On the shore of White Rock Lake | 位于白石湖畔 |
| `idea\|dallas-fort-worth\|The Kimbell Art Museum in Fort Worth\|title` | The Kimbell Art Museum in Fort Worth | 沃思堡的金贝尔艺术博物馆 |
| `idea\|dallas-fort-worth\|The Kimbell Art Museum in Fort Worth\|note` | Louis Kahn's vaulted galleries | 路易斯·康设计的拱顶展厅 |
| `idea\|dallas-fort-worth\|The Nasher Sculpture Center\|title` | The Nasher Sculpture Center | 纳舍尔雕塑中心 |
| `idea\|dallas-fort-worth\|Dallas Museum of Art and the Arts District\|title` | Dallas Museum of Art and the Arts District | 达拉斯艺术博物馆和艺术区 |
| `idea\|dallas-fort-worth\|Klyde Warren Park\|title` | Klyde Warren Park | 克莱德·沃伦公园 |
| `idea\|dallas-fort-worth\|AT&T Stadium tour in Arlington\|title` | AT&T Stadium tour in Arlington | 参观阿灵顿的 AT&T 体育场 |
| `idea\|dallas-fort-worth\|Bishop Arts District's shops and murals\|title` | Bishop Arts District's shops and murals | 主教艺术区的商店和壁画 |
| `idea\|dallas-fort-worth\|Sunset from Reunion Tower\|title` | Sunset from Reunion Tower | 在重聚塔看日落 |
| `idea\|dallas-fort-worth\|Live music in Deep Ellum\|title` | Live music in Deep Ellum | 深埃勒姆的现场音乐 |
| `idea\|dallas-fort-worth\|Rodeo night at the Stockyards\|title` | Rodeo night at the Stockyards | 牲畜交易场的牛仔竞技之夜 |
| `idea\|dallas-fort-worth\|Rodeo night at the Stockyards\|note` | Weekend nights | 周末晚上 |
| `idea\|dallas-fort-worth\|Two-stepping at Billy Bob's Texas\|note` | A huge honky-tonk | 超大的乡村音乐酒吧 |
| `idea\|dallas-fort-worth\|Egg-and-potato tacos from a taquería\|title` | Egg-and-potato tacos from a taquería | 塔可店的鸡蛋土豆塔可 |
| `idea\|dallas-fort-worth\|Egg-and-potato tacos from a taquería\|note` | With salsa verde | 配墨西哥绿莎莎酱 |
| `idea\|dallas-fort-worth\|Kolaches from a Czech bakery\|note` | A Texas favorite | 得州人的最爱 |
| `idea\|dallas-fort-worth\|Biscuits and gravy at a diner\|title` | Biscuits and gravy at a diner | 美式小馆的司康配肉汁酱 |
| `idea\|dallas-fort-worth\|Migas at a Tex-Mex café\|title` | Migas at a Tex-Mex café | 得州墨西哥菜馆的玉米片炒蛋 |
| `idea\|dallas-fort-worth\|Migas at a Tex-Mex café\|note` | Eggs with crisp tortilla strips | 鸡蛋炒香脆玉米饼条 |
| `idea\|dallas-fort-worth\|Coffee and pastries in Bishop Arts\|title` | Coffee and pastries in Bishop Arts | 主教艺术区的咖啡和糕点 |
| `idea\|dallas-fort-worth\|Brisket at a Texas barbecue joint\|title` | Brisket at a Texas barbecue joint | 得州烧烤店的烟熏牛胸肉 |
| `idea\|dallas-fort-worth\|Brisket at a Texas barbecue joint\|note` | Ordered by the pound | 按磅点 |
| `idea\|dallas-fort-worth\|Tex-Mex enchiladas with chili gravy\|title` | Tex-Mex enchiladas with chili gravy | 得州墨西哥式辣酱卷饼，淋辣肉汁 |
| `idea\|dallas-fort-worth\|Chicken-fried steak with cream gravy\|title` | Chicken-fried steak with cream gravy | 乡村炸牛排配奶油肉汁 |
| `idea\|dallas-fort-worth\|Burgers at a Stockyards saloon\|title` | Burgers at a Stockyards saloon | 牲畜交易场西部酒馆的汉堡 |
| `idea\|dallas-fort-worth\|Food trucks at Klyde Warren Park\|title` | Food trucks at Klyde Warren Park | 克莱德·沃伦公园的餐车 |
| `idea\|dallas-fort-worth\|Sizzling fajitas at a Tex-Mex restaurant\|title` | Sizzling fajitas at a Tex-Mex restaurant | 得州墨西哥菜馆的铁板法吉塔 |
| `idea\|dallas-fort-worth\|Beef ribs at a barbecue joint\|title` | Beef ribs at a barbecue joint | 烧烤店的牛肋排 |
| `idea\|dallas-fort-worth\|A bowl of Texas chili, no beans\|title` | A bowl of Texas chili, no beans | 一碗不放豆子的得州辣肉酱 |
| `idea\|dallas-fort-worth\|Steaks in a Fort Worth steakhouse\|title` | Steaks in a Fort Worth steakhouse | 沃思堡牛排馆的牛排 |
| `idea\|dallas-fort-worth\|Steaks in a Fort Worth steakhouse\|note` | Cowboy-sized ribeyes | 牛仔分量的肋眼牛排 |
| `idea\|dallas-fort-worth\|Restaurants by Klyde Warren Park\|title` | Restaurants by Klyde Warren Park | 克莱德·沃伦公园旁的餐厅 |
| `idea\|dallas-fort-worth\|Restaurants by Klyde Warren Park\|note` | In Uptown, across the deck park | 位于上城区，就在公园对面 |
| `idea\|dallas-fort-worth\|Pizza and craft beer in Deep Ellum\|title` | Pizza and craft beer in Deep Ellum | 深埃勒姆的比萨和精酿啤酒 |
| `idea\|dallas-fort-worth\|Restaurants in the Bishop Arts District\|title` | Restaurants in the Bishop Arts District | 主教艺术区的餐厅 |
| `idea\|delhi\|Lodhi Garden at sunrise\|title` | Lodhi Garden at sunrise | 日出时的洛迪花园 |
| `idea\|delhi\|Day trip to Agra's Taj Mahal\|title` | Day trip to Agra's Taj Mahal | 阿格拉泰姬陵一日游 |
| `idea\|delhi\|Day trip to Agra's Taj Mahal\|note` | Leave before dawn | 天亮前出发 |
| `idea\|delhi\|Red Fort\|title` | Red Fort | 红堡 |
| `idea\|delhi\|Jama Masjid and the lanes of Chandni Chowk\|title` | Jama Masjid and the lanes of Chandni Chowk | 贾玛清真寺和月光集市的小巷 |
| `idea\|delhi\|Humayun's Tomb\|title` | Humayun's Tomb | 胡马雍陵 |
| `idea\|delhi\|Qutub Minar\|title` | Qutub Minar | 顾特卜塔 |
| `idea\|delhi\|Lotus Temple\|title` | Lotus Temple | 莲花寺 |
| `idea\|delhi\|Hauz Khas's lake, ruins and deer park\|title` | Hauz Khas's lake, ruins and deer park | 豪兹卡斯的湖泊、遗迹和鹿园 |
| `idea\|delhi\|Sound and light show at the Red Fort\|title` | Sound and light show at the Red Fort | 红堡的声光秀 |
| `idea\|delhi\|Qawwali at the Nizamuddin Dargah\|title` | Qawwali at the Nizamuddin Dargah | 尼扎姆丁圣陵的苏菲卡瓦利音乐 |
| `idea\|delhi\|Qawwali at the Nizamuddin Dargah\|note` | Thursday evenings | 每周四晚上 |
| `idea\|delhi\|Akshardham's evening water show\|title` | Akshardham's evening water show | 阿克沙尔达姆神庙的夜间水幕秀 |
| `idea\|delhi\|Chole bhature at a dhaba\|title` | Chole bhature at a dhaba | 路边小馆的鹰嘴豆咖喱配炸饼 |
| `idea\|delhi\|Chole bhature at a dhaba\|note` | Spicy chickpeas with fried bread | 辣味鹰嘴豆配油炸面饼 |
| `idea\|delhi\|Masala chai and samosas from a chai stall\|title` | Masala chai and samosas from a chai stall | 茶摊的马萨拉奶茶和咖喱角 |
| `idea\|delhi\|Idli and dosa at a South Indian café\|title` | Idli and dosa at a South Indian café | 南印度小馆的米糕和多萨饼 |
| `idea\|delhi\|Bedmi puri and potato curry in Old Delhi\|title` | Bedmi puri and potato curry in Old Delhi | 旧德里的豆馅炸饼配土豆咖喱 |
| `idea\|delhi\|Coffee and pastries at Khan Market\|note` | Next to Lodhi Garden | 就在洛迪花园旁 |
| `idea\|delhi\|A thali at a vegetarian restaurant\|title` | A thali at a vegetarian restaurant | 素食餐馆的塔利拼盘 |
| `idea\|delhi\|Rajma chawal, Delhi's beans and rice\|title` | Rajma chawal, Delhi's beans and rice | 德里风味红腰豆咖喱饭 |
| `idea\|delhi\|Chaat from a street stall\|title` | Chaat from a street stall | 街边摊的恰特小吃 |
| `idea\|delhi\|Chaat from a street stall\|note` | Golgappe and aloo tikki | 酸辣水球和土豆饼 |
| `idea\|delhi\|Parathas in Chandni Chowk\|title` | Parathas in Chandni Chowk | 月光集市的印度抛饼 |
| `idea\|delhi\|Parathas in Chandni Chowk\|note` | On Paratha Wali Gali | 就在抛饼巷 |
| `idea\|delhi\|Andhra meals at Andhra Bhavan\|title` | Andhra meals at Andhra Bhavan | 安得拉邦会馆的安得拉风味拼盘 |
| `idea\|delhi\|Andhra meals at Andhra Bhavan\|note` | Rice and curries on a banana leaf | 蕉叶上盛着米饭和咖喱 |
| `idea\|delhi\|Restaurants by the Qutub Minar\|title` | Restaurants by the Qutub Minar | 顾特卜塔旁的餐厅 |
| `idea\|delhi\|Butter chicken at a Punjabi restaurant\|title` | Butter chicken at a Punjabi restaurant | 旁遮普餐馆的黄油鸡 |
| `idea\|delhi\|Butter chicken at a Punjabi restaurant\|note` | Delhi claims the invention | 德里自称发源地 |
| `idea\|delhi\|Dal makhani and tandoori breads\|title` | Dal makhani and tandoori breads | 黄油扁豆咖喱和坦都里烤饼 |
| `idea\|delhi\|Tandoori chicken at a dhaba\|title` | Tandoori chicken at a dhaba | 路边小馆的坦都里烤鸡 |
| `idea\|delhi\|Mutton korma and kebabs at Karim's\|note` | Near Jama Masjid since 1913 | 自 1913 年起开在贾玛清真寺旁 |
| `idea\|delhi\|Kebabs on the lanes by the Nizamuddin Dargah\|title` | Kebabs on the lanes by the Nizamuddin Dargah | 尼扎姆丁圣陵旁小巷的烤肉串 |
| `idea\|delhi\|Restaurants and rooftops in Hauz Khas Village\|title` | Restaurants and rooftops in Hauz Khas Village | 豪兹卡斯村的餐厅和屋顶露台 |
| `idea\|denver\|Red Rocks Amphitheatre at sunrise\|title` | Red Rocks Amphitheatre at sunrise | 日出时的红石露天剧场 |
| `idea\|denver\|Foothills hike above Golden\|title` | Foothills hike above Golden | 戈尔登城外的山麓徒步 |
| `idea\|denver\|Day trip to Rocky Mountain National Park\|title` | Day trip to Rocky Mountain National Park | 落基山国家公园一日游 |
| `idea\|denver\|Day trip to Rocky Mountain National Park\|note` | About 90 minutes northwest | 往西北约 90 分钟车程 |
| `idea\|denver\|Skiing at a resort off I-70\|title` | Skiing at a resort off I-70 | 去 70 号州际公路旁的雪场滑雪 |
| `idea\|denver\|Denver Art Museum\|title` | Denver Art Museum | 丹佛艺术博物馆 |
| `idea\|denver\|Colorado State Capitol and Civic Center\|title` | Colorado State Capitol and Civic Center | 科罗拉多州议会大厦和市政中心 |
| `idea\|denver\|The Denver Mint's coin tour\|title` | The Denver Mint's coin tour | 参观丹佛铸币厂 |
| `idea\|denver\|The Denver Mint's coin tour\|note` | Book ahead | 建议提前预订 |
| `idea\|denver\|RiNo's street murals\|title` | RiNo's street murals | 里诺艺术区的街头壁画 |
| `idea\|denver\|Larimer Square and LoDo\|title` | Larimer Square and LoDo | 拉里默广场和下城区 |
| `idea\|denver\|Denver Botanic Gardens\|title` | Denver Botanic Gardens | 丹佛植物园 |
| `idea\|denver\|Brewery tour in RiNo\|title` | Brewery tour in RiNo | 里诺艺术区的啤酒厂之旅 |
| `idea\|denver\|LoHi's shops and Victorian side streets\|title` | LoHi's shops and Victorian side streets | 下高地区的商店和维多利亚式小街 |
| `idea\|denver\|Sunset over the Rockies from Lookout Mountain\|title` | Sunset over the Rockies from Lookout Mountain | 在瞭望山看落基山脉的日落 |
| `idea\|denver\|A concert at Red Rocks\|title` | A concert at Red Rocks | 红石露天剧场的音乐会 |
| `idea\|denver\|A Rockies game at Coors Field\|title` | A Rockies game at Coors Field | 在库尔斯球场看落基队比赛 |
| `idea\|denver\|Comedy or jazz downtown\|title` | Comedy or jazz downtown | 市中心的喜剧或爵士乐 |
| `idea\|denver\|A burrito smothered in green chile\|title` | A burrito smothered in green chile | 淋满青辣椒酱的墨西哥卷饼 |
| `idea\|denver\|A Denver omelet at a neighborhood diner\|title` | A Denver omelet at a neighborhood diner | 街坊小馆的丹佛煎蛋卷 |
| `idea\|denver\|A Denver omelet at a neighborhood diner\|note` | Ham, peppers and onions | 火腿、青椒和洋葱 |
| `idea\|denver\|Coffee and a cinnamon roll at a local roaster\|title` | Coffee and a cinnamon roll at a local roaster | 本地烘焙咖啡馆的咖啡和肉桂卷 |
| `idea\|denver\|Coffee and pastries in Union Station's Great Hall\|title` | Coffee and pastries in Union Station's Great Hall | 联合车站大厅的咖啡和糕点 |
| `idea\|denver\|Cafés on Golden's Washington Avenue\|title` | Cafés on Golden's Washington Avenue | 戈尔登华盛顿大道的咖啡馆 |
| `idea\|denver\|A bison burger\|title` | A bison burger | 野牛肉汉堡 |
| `idea\|denver\|A bison burger\|note` | Colorado-raised | 科罗拉多本地养殖 |
| `idea\|denver\|Tacos from a taquería\|title` | Tacos from a taquería | 塔可店的塔可 |
| `idea\|denver\|Pho at a Vietnamese noodle shop\|title` | Pho at a Vietnamese noodle shop | 越南粉店的河粉 |
| `idea\|denver\|Cafés and bars in Union Station\|title` | Cafés and bars in Union Station | 联合车站里的咖啡馆和酒吧 |
| `idea\|denver\|Food trucks in Civic Center Park\|title` | Food trucks in Civic Center Park | 市政中心公园的餐车 |
| `idea\|denver\|Food halls in RiNo\|title` | Food halls in RiNo | 里诺艺术区的美食大厅 |
| `idea\|denver\|Bison steak at a Western steakhouse\|title` | Bison steak at a Western steakhouse | 西部牛排馆的野牛排 |
| `idea\|denver\|Green chile stew at a Mexican restaurant\|title` | Green chile stew at a Mexican restaurant | 墨西哥餐馆的青辣椒炖肉 |
| `idea\|denver\|Green chile stew at a Mexican restaurant\|note` | A Denver staple | 丹佛人的家常美食 |
| `idea\|denver\|Craft beer and pub fare at a brewpub\|title` | Craft beer and pub fare at a brewpub | 自酿啤酒馆的精酿和酒馆小食 |
| `idea\|denver\|Restaurants around Larimer Square\|title` | Restaurants around Larimer Square | 拉里默广场周边的餐厅 |
| `idea\|denver\|Restaurants in RiNo's old warehouses\|title` | Restaurants in RiNo's old warehouses | 里诺艺术区老仓库里的餐厅 |
| `idea\|denver\|Restaurants on Highland's 32nd Avenue\|title` | Restaurants on Highland's 32nd Avenue | 高地区第 32 大道的餐厅 |
| `idea\|denver\|Restaurants in the Golden Triangle\|title` | Restaurants in the Golden Triangle | 金三角区的餐厅 |
| `idea\|denver\|Restaurants in the Golden Triangle\|note` | Near the art museum | 靠近丹佛艺术博物馆 |
| `idea\|guangzhou\|Morning tai chi in Yuexiu Park\|title` | Morning tai chi in Yuexiu Park | 清晨在越秀公园打太极 |
| `idea\|guangzhou\|Chen Clan Ancestral Hall\|title` | Chen Clan Ancestral Hall | 陈家祠 |
| `idea\|guangzhou\|Day trip to Foshan's Ancestral Temple\|title` | Day trip to Foshan's Ancestral Temple | 佛山祖庙一日游 |
| `idea\|guangzhou\|Day trip to Foshan's Ancestral Temple\|note` | Linked to Guangzhou by metro | 有地铁与广州相连 |
| `idea\|guangzhou\|Shamian Island's colonial streets\|title` | Shamian Island's colonial streets | 沙面的欧陆风情老街 |
| `idea\|guangzhou\|Guangdong Museum\|title` | Guangdong Museum | 广东省博物馆 |
| `idea\|guangzhou\|Sun Yat-sen Memorial Hall\|title` | Sun Yat-sen Memorial Hall | 中山纪念堂 |
| `idea\|guangzhou\|Enning Road's arcades and Shangxiajiu street\|title` | Enning Road's arcades and Shangxiajiu street | 恩宁路骑楼和上下九步行街 |
| `idea\|guangzhou\|Enning Road's arcades and Shangxiajiu street\|note` | Old Xiguan shophouses | 老西关的骑楼商铺 |
| `idea\|guangzhou\|Canton Tower views\|title` | Canton Tower views | 登广州塔观景 |
| `idea\|guangzhou\|Huacheng Square and the opera house\|title` | Huacheng Square and the opera house | 花城广场和广州大剧院 |
| `idea\|guangzhou\|Baiyun Mountain\|title` | Baiyun Mountain | 白云山 |
| `idea\|guangzhou\|Beijing Road and its old road under glass\|title` | Beijing Road and its old road under glass | 北京路和玻璃下的千年古道 |
| `idea\|guangzhou\|Pearl River night cruise\|title` | Pearl River night cruise | 珠江夜游 |
| `idea\|guangzhou\|A riverside walk on Yanjiang Road\|title` | A riverside walk on Yanjiang Road | 沿江路的江边漫步 |
| `idea\|guangzhou\|Canton Tower lit up from the river\|title` | Canton Tower lit up from the river | 在珠江边看广州塔亮灯 |
| `idea\|guangzhou\|Dim sum and tea at an old teahouse\|title` | Dim sum and tea at an old teahouse | 老茶楼的点心和茶 |
| `idea\|guangzhou\|Dim sum and tea at an old teahouse\|note` | Har gow and char siu bao | 虾饺和叉烧包 |
| `idea\|guangzhou\|Cheung fun rice rolls from a street stall\|title` | Cheung fun rice rolls from a street stall | 街边摊的肠粉 |
| `idea\|guangzhou\|Congee with century egg and pork\|title` | Congee with century egg and pork | 皮蛋瘦肉粥 |
| `idea\|guangzhou\|Coffee in a colonial villa on Shamian Island\|title` | Coffee in a colonial villa on Shamian Island | 在沙面的西式老洋房喝咖啡 |
| `idea\|guangzhou\|Roast goose and char siu over rice\|title` | Roast goose and char siu over rice | 烧鹅叉烧饭 |
| `idea\|guangzhou\|Claypot rice at a local eatery\|title` | Claypot rice at a local eatery | 本地小馆的煲仔饭 |
| `idea\|guangzhou\|Beef ho fun, wok-fried rice noodles\|title` | Beef ho fun, wok-fried rice noodles | 干炒牛河 |
| `idea\|guangzhou\|Wonton noodles and roast meats in Xiguan\|title` | Wonton noodles and roast meats in Xiguan | 西关的云吞面和烧味 |
| `idea\|guangzhou\|Cantonese restaurants in Zhujiang New Town's malls\|title` | Cantonese restaurants in Zhujiang New Town's malls | 珠江新城商场里的粤菜馆 |
| `idea\|guangzhou\|Snack shops along Beijing Road\|title` | Snack shops along Beijing Road | 北京路沿街的小吃店 |
| `idea\|guangzhou\|Steamed fish and seafood picked from the tank\|title` | Steamed fish and seafood picked from the tank | 现挑现蒸的鲜鱼和海鲜 |
| `idea\|guangzhou\|White-cut chicken with ginger and scallion\|title` | White-cut chicken with ginger and scallion | 姜葱白切鸡 |
| `idea\|guangzhou\|Slow-boiled soup and stir-fries at a family restaurant\|title` | Slow-boiled soup and stir-fries at a family restaurant | 家常馆子的老火靓汤和小炒 |
| `idea\|guangzhou\|Late-night siu yeh at a street stall\|title` | Late-night siu yeh at a street stall | 深夜的街边大排档 |
| `idea\|guangzhou\|Late-night siu yeh at a street stall\|note` | Skewers, congee and noodles | 烤串、粥和面 |
| `idea\|guangzhou\|Riverside restaurants facing the Canton Tower\|title` | Riverside restaurants facing the Canton Tower | 面朝广州塔的江边餐厅 |
| `idea\|guangzhou\|Cantonese restaurants off Beijing Road\|title` | Cantonese restaurants off Beijing Road | 北京路旁的粤菜馆 |
| `idea\|madrid\|Retiro Park at sunrise\|title` | Retiro Park at sunrise | 日出时的丽池公园 |
| `idea\|madrid\|Prado Museum\|title` | Prado Museum | 普拉多博物馆 |
| `idea\|madrid\|Day trip to Toledo\|title` | Day trip to Toledo | 托莱多一日游 |
| `idea\|madrid\|Day trip to Toledo\|note` | Half an hour by fast train | 乘高铁半小时 |
| `idea\|madrid\|El Rastro flea market\|title` | El Rastro flea market | 拉斯特罗跳蚤市场 |
| `idea\|madrid\|El Rastro flea market\|note` | Sunday mornings only | 只在周日上午开放 |
| `idea\|madrid\|Royal Palace of Madrid\|title` | Royal Palace of Madrid | 马德里王宫 |
| `idea\|madrid\|Reina Sofía and Guernica\|title` | Reina Sofía and Guernica | 索菲亚王后艺术中心和《格尔尼卡》 |
| `idea\|madrid\|Almudena Cathedral, beside the palace\|title` | Almudena Cathedral, beside the palace | 王宫旁的阿尔穆德纳大教堂 |
| `idea\|madrid\|Plaza Mayor and the old town\|title` | Plaza Mayor and the old town | 马约尔广场和老城区 |
| `idea\|madrid\|Thyssen-Bornemisza Museum\|title` | Thyssen-Bornemisza Museum | 提森-博内米萨博物馆 |
| `idea\|madrid\|Gran Vía's shops and rooftops\|title` | Gran Vía's shops and rooftops | 格兰大道的商店和屋顶露台 |
| `idea\|madrid\|Rowing on the Retiro's lake and the Crystal Palace\|title` | Rowing on the Retiro's lake and the Crystal Palace | 丽池公园湖上划船和水晶宫 |
| `idea\|madrid\|Sunset at the Temple of Debod\|title` | Sunset at the Temple of Debod | 在德波神庙看日落 |
| `idea\|madrid\|Tapas crawl in La Latina\|title` | Tapas crawl in La Latina | 在拉蒂纳区串吧吃塔帕斯 |
| `idea\|madrid\|Flamenco show\|title` | Flamenco show | 弗拉门戈表演 |
| `idea\|madrid\|Tostada con tomate and a café con leche\|title` | Tostada con tomate and a café con leche | 番茄吐司配牛奶咖啡 |
| `idea\|madrid\|Tostada con tomate and a café con leche\|note` | Toast with tomato and olive oil | 吐司配番茄和橄榄油 |
| `idea\|madrid\|Tortilla española by the slice at a bar\|title` | Tortilla española by the slice at a bar | 酒吧里按块点的西班牙土豆蛋饼 |
| `idea\|madrid\|A napolitana de chocolate from a bakery\|title` | A napolitana de chocolate from a bakery | 面包店的巧克力酥 |
| `idea\|madrid\|Churros and chocolate at San Ginés\|note` | Since 1894 | 自 1894 年起营业 |
| `idea\|madrid\|The menú del día at a neighborhood bar\|title` | The menú del día at a neighborhood bar | 街坊酒吧的每日套餐 |
| `idea\|madrid\|The menú del día at a neighborhood bar\|note` | Three courses, bread and wine | 三道菜，含面包和葡萄酒 |
| `idea\|madrid\|Cocido madrileño, the chickpea stew\|title` | Cocido madrileño, the chickpea stew | 马德里鹰嘴豆炖菜 |
| `idea\|madrid\|Cocido madrileño, the chickpea stew\|note` | Best in winter | 冬天吃最好 |
| `idea\|madrid\|Huevos rotos at a tapas bar\|title` | Huevos rotos at a tapas bar | 塔帕斯酒吧的碎蛋土豆 |
| `idea\|madrid\|Huevos rotos at a tapas bar\|note` | Fried eggs over potatoes and ham | 煎蛋盖在土豆和火腿上 |
| `idea\|madrid\|Tapas stalls at Mercado de San Miguel\|title` | Tapas stalls at Mercado de San Miguel | 圣米格尔市场的塔帕斯摊位 |
| `idea\|madrid\|A bocadillo de calamares near Plaza Mayor\|title` | A bocadillo de calamares near Plaza Mayor | 马约尔广场附近的炸鱿鱼三明治 |
| `idea\|madrid\|A bocadillo de calamares near Plaza Mayor\|note` | A fried squid sandwich | 面包里夹满炸鱿鱼圈 |
| `idea\|madrid\|Tapas in the Barrio de las Letras\|title` | Tapas in the Barrio de las Letras | 文学区的塔帕斯 |
| `idea\|madrid\|Tapas in the Barrio de las Letras\|note` | Steps from the Prado | 离普拉多博物馆几步之遥 |
| `idea\|madrid\|Vermouth and tapas after the Rastro\|title` | Vermouth and tapas after the Rastro | 逛完跳蚤市场来杯味美思配塔帕斯 |
| `idea\|madrid\|Jamón ibérico and wine at a tapas bar\|title` | Jamón ibérico and wine at a tapas bar | 塔帕斯酒吧的伊比利亚火腿配葡萄酒 |
| `idea\|madrid\|Patatas bravas and croquetas at a bar\|title` | Patatas bravas and croquetas at a bar | 酒吧的辣酱土豆块和可乐饼 |
| `idea\|madrid\|Seafood at a marisquería\|title` | Seafood at a marisquería | 西班牙海鲜馆的鲜美海鲜 |
| `idea\|madrid\|Roast suckling pig at Botín\|note` | Open since 1725 | 1725 年开业至今 |
| `idea\|madrid\|Wine bars around Plaza de Santa Ana\|title` | Wine bars around Plaza de Santa Ana | 圣安娜广场周边的葡萄酒吧 |
| `idea\|madrid\|Rooftop terraces on Gran Vía\|title` | Rooftop terraces on Gran Vía | 格兰大道的屋顶露台餐厅 |
| `idea\|seoul\|Gyeongbokgung Palace as it opens\|title` | Gyeongbokgung Palace as it opens | 景福宫一开门就入宫参观 |
| `idea\|seoul\|Bukchon Hanok Village\|title` | Bukchon Hanok Village | 北村韩屋村 |
| `idea\|seoul\|DMZ tour, booked ahead\|title` | DMZ tour, booked ahead | DMZ 非军事区之旅，需提前预订 |
| `idea\|seoul\|DMZ tour, booked ahead\|note` | Bring your passport | 记得带护照 |
| `idea\|seoul\|National Museum of Korea\|title` | National Museum of Korea | 韩国国立中央博物馆 |
| `idea\|seoul\|Changdeokgung and its Secret Garden\|title` | Changdeokgung and its Secret Garden | 昌德宫和后苑 |
| `idea\|seoul\|The War Memorial of Korea\|title` | The War Memorial of Korea | 韩国战争纪念馆 |
| `idea\|seoul\|Gwanghwamun Square and King Sejong's statue\|title` | Gwanghwamun Square and King Sejong's statue | 光化门广场和世宗大王像 |
| `idea\|seoul\|Insadong's tea houses and crafts\|title` | Insadong's tea houses and crafts | 仁寺洞的茶馆和手工艺品 |
| `idea\|seoul\|Ikseon-dong's hanok cafés and alleys\|title` | Ikseon-dong's hanok cafés and alleys | 益善洞的韩屋咖啡馆和小巷 |
| `idea\|seoul\|Hike up Namsan to N Seoul Tower\|title` | Hike up Namsan to N Seoul Tower | 徒步登南山到 N 首尔塔 |
| `idea\|seoul\|Han River park by bike\|title` | Han River park by bike | 骑车游汉江公园 |
| `idea\|seoul\|Cherry blossoms along Yeouido\|title` | Cherry blossoms along Yeouido | 汝矣岛沿路赏樱 |
| `idea\|seoul\|Autumn leaves in the palace gardens\|title` | Autumn leaves in the palace gardens | 古宫庭园赏秋叶 |
| `idea\|seoul\|A walk along the Cheonggyecheon stream at dusk\|title` | A walk along the Cheonggyecheon stream at dusk | 黄昏时漫步清溪川 |
| `idea\|seoul\|Myeongdong's street food\|title` | Myeongdong's street food | 明洞的街头小吃 |
| `idea\|seoul\|Hongdae's music and nightlife\|title` | Hongdae's music and nightlife | 弘大的音乐和夜生活 |
| `idea\|seoul\|Haejangguk, the morning soup\|title` | Haejangguk, the morning soup | 醒酒汤，韩国人的晨间热汤 |
| `idea\|seoul\|Toast from a street stall\|title` | Toast from a street stall | 街边摊的韩式吐司 |
| `idea\|seoul\|Toast from a street stall\|note` | Egg, cabbage and a little sugar | 鸡蛋、卷心菜加一点糖 |
| `idea\|seoul\|Juk at a rice porridge shop\|title` | Juk at a rice porridge shop | 粥店的韩式粥 |
| `idea\|seoul\|Juk at a rice porridge shop\|note` | Try pumpkin or abalone | 试试南瓜粥或鲍鱼粥 |
| `idea\|seoul\|Pastries and coffee at a Seoul café\|title` | Pastries and coffee at a Seoul café | 首尔咖啡馆的糕点和咖啡 |
| `idea\|seoul\|Mung bean pancakes and gimbap at Gwangjang Market\|title` | Mung bean pancakes and gimbap at Gwangjang Market | 广藏市场的绿豆煎饼和紫菜包饭 |
| `idea\|seoul\|Bibimbap at a Korean restaurant\|title` | Bibimbap at a Korean restaurant | 韩国料理店的拌饭 |
| `idea\|seoul\|Kimchi stew at a neighborhood restaurant\|title` | Kimchi stew at a neighborhood restaurant | 街坊小馆的泡菜汤 |
| `idea\|seoul\|Tteokbokki and fried snacks at a bunsik shop\|title` | Tteokbokki and fried snacks at a bunsik shop | 粉食店的炒年糕和炸物 |
| `idea\|seoul\|Naengmyeon, cold buckwheat noodles\|title` | Naengmyeon, cold buckwheat noodles | 韩式荞麦冷面 |
| `idea\|seoul\|Naengmyeon, cold buckwheat noodles\|note` | A summer favorite | 夏天的最爱 |
| `idea\|seoul\|Samgyetang near Gyeongbokgung\|title` | Samgyetang near Gyeongbokgung | 景福宫附近的参鸡汤 |
| `idea\|seoul\|Samgyetang near Gyeongbokgung\|note` | Ginseng chicken soup | 人参炖鸡汤 |
| `idea\|seoul\|Kalguksu noodle soup in Myeongdong\|title` | Kalguksu noodle soup in Myeongdong | 明洞的刀切面 |
| `idea\|seoul\|Korean barbecue, grilled at your table\|title` | Korean barbecue, grilled at your table | 桌边现烤的韩式烤肉 |
| `idea\|seoul\|Korean barbecue, grilled at your table\|note` | Pork belly with lettuce wraps | 五花肉配生菜包着吃 |
| `idea\|seoul\|Fried chicken and beer\|title` | Fried chicken and beer | 炸鸡配啤酒 |
| `idea\|seoul\|Fried chicken and beer\|note` | Chimaek, as Seoul calls it | 首尔人简称“炸啤” |
| `idea\|seoul\|Dakgalbi, spicy stir-fried chicken\|title` | Dakgalbi, spicy stir-fried chicken | 韩式辣炒鸡排 |
| `idea\|seoul\|Pojangmacha tents in Jongno\|title` | Pojangmacha tents in Jongno | 钟路的布帐马车小摊 |
| `idea\|seoul\|Pojangmacha tents in Jongno\|note` | Soju and snacks under the tarp | 帐篷下喝烧酒、吃小菜 |
| `idea\|seoul\|Restaurants on Hongdae's side streets\|title` | Restaurants on Hongdae's side streets | 弘大小巷里的餐厅 |
| `idea\|seoul\|Global restaurants in Itaewon\|title` | Global restaurants in Itaewon | 梨泰院的各国餐厅 |
| `idea\|shanghai\|The Bund at sunrise\|title` | The Bund at sunrise | 外滩看日出 |
| `idea\|shanghai\|Tai chi and dancing in Fuxing Park\|title` | Tai chi and dancing in Fuxing Park | 复兴公园的太极拳和广场舞 |
| `idea\|shanghai\|Tai chi and dancing in Fuxing Park\|note` | Locals gather from dawn | 市民天一亮就来晨练 |
| `idea\|shanghai\|Yu Garden and the old town\|title` | Yu Garden and the old town | 豫园和老城厢 |
| `idea\|shanghai\|Day trip to Zhujiajiao water town\|title` | Day trip to Zhujiajiao water town | 朱家角水乡古镇一日游 |
| `idea\|shanghai\|Day trip to Zhujiajiao water town\|note` | Metro line 17 runs there | 地铁 17 号线可直达 |
| `idea\|shanghai\|Shanghai Museum\|title` | Shanghai Museum | 上海博物馆 |
| `idea\|shanghai\|Jade Buddha Temple\|title` | Jade Buddha Temple | 玉佛禅寺 |
| `idea\|shanghai\|Wukang Road's plane trees and old villas\|title` | Wukang Road's plane trees and old villas | 武康路的梧桐树和老洋房 |
| `idea\|shanghai\|Jing'an Temple's gilded halls\|title` | Jing'an Temple's gilded halls | 静安寺金碧辉煌的殿宇 |
| `idea\|shanghai\|Tianzifang's lanes and shops\|title` | Tianzifang's lanes and shops | 田子坊的弄堂和小店 |
| `idea\|shanghai\|Xintiandi's shikumen lanes\|title` | Xintiandi's shikumen lanes | 新天地的石库门弄堂 |
| `idea\|shanghai\|Xintiandi's shikumen lanes\|note` | Restored stone-gate houses | 修缮一新的石库门老房子 |
| `idea\|shanghai\|Shanghai Tower's observation deck\|title` | Shanghai Tower's observation deck | 上海中心大厦观光厅 |
| `idea\|shanghai\|Nanjing Road's walking street\|title` | Nanjing Road's walking street | 南京路步行街 |
| `idea\|shanghai\|Huangpu River cruise\|title` | Huangpu River cruise | 黄浦江游船 |
| `idea\|shanghai\|The Pudong skyline from the Bund at night\|title` | The Pudong skyline from the Bund at night | 从外滩眺望浦东夜景 |
| `idea\|shanghai\|Jazz at the Peace Hotel\|title` | Jazz at the Peace Hotel | 在和平饭店听爵士乐 |
| `idea\|shanghai\|Xiaolongbao in an Old Town dumpling house\|title` | Xiaolongbao in an Old Town dumpling house | 老城厢汤包馆的小笼包 |
| `idea\|shanghai\|Xiaolongbao in an Old Town dumpling house\|note` | Nibble a hole and sip the soup | 先咬个小口，再吸汤汁 |
| `idea\|shanghai\|Shengjian bao, pan-fried pork buns\|title` | Shengjian bao, pan-fried pork buns | 鲜肉生煎包 |
| `idea\|shanghai\|Shengjian bao, pan-fried pork buns\|note` | Crisp bottoms, soup inside | 底部焦脆，里面有汤汁 |
| `idea\|shanghai\|Cifantuan, sticky rice rolled round youtiao\|title` | Cifantuan, sticky rice rolled round youtiao | 糯米裹油条的粢饭团 |
| `idea\|shanghai\|Cifantuan, sticky rice rolled round youtiao\|note` | Sweet or savory, from a street stall | 甜咸都有，街边小摊就能买 |
| `idea\|shanghai\|Jianbing, an egg crepe from a street cart\|title` | Jianbing, an egg crepe from a street cart | 街边小推车上的煎饼果子 |
| `idea\|shanghai\|Jianbing, an egg crepe from a street cart\|note` | Folded round a crisp cracker | 裹着香脆的薄脆 |
| `idea\|shanghai\|Shanghainese home cooking in the French Concession\|title` | Shanghainese home cooking in the French Concession | 法租界里的上海家常菜 |
| `idea\|shanghai\|Shanghainese home cooking in the French Concession\|note` | Try the hongshao rou | 尝尝红烧肉 |
| `idea\|shanghai\|Scallion oil noodles at a noodle shop\|title` | Scallion oil noodles at a noodle shop | 面馆里的葱油面 |
| `idea\|shanghai\|Pork and shepherd's purse wontons in soup\|title` | Pork and shepherd's purse wontons in soup | 荠菜鲜肉馄饨汤 |
| `idea\|shanghai\|Pork and shepherd's purse wontons in soup\|note` | The big Shanghai kind | 上海特色的大馄饨 |
| `idea\|shanghai\|Noodles topped with a fried pork chop\|title` | Noodles topped with a fried pork chop | 炸猪排浇头的大排面 |
| `idea\|shanghai\|Noodles topped with a fried pork chop\|note` | An old Shanghai noodle-shop dish | 上海老面馆的经典 |
| `idea\|shanghai\|Snacks in the Yu Garden bazaar\|title` | Snacks in the Yu Garden bazaar | 豫园商城的小吃 |
| `idea\|shanghai\|Snacks in the Yu Garden bazaar\|note` | Try tangyuan, sweet rice balls | 尝尝甜汤圆 |
| `idea\|shanghai\|Dim sum in a grand hotel on the Bund\|title` | Dim sum in a grand hotel on the Bund | 外滩豪华酒店里的点心 |
| `idea\|shanghai\|Dim sum in a grand hotel on the Bund\|note` | Cantonese, served at midday | 粤式点心，中午供应 |
| `idea\|shanghai\|Zongzi and braised pork by Zhujiajiao's canals\|title` | Zongzi and braised pork by Zhujiajiao's canals | 朱家角河边的粽子和扎肉 |
| `idea\|shanghai\|Zongzi and braised pork by Zhujiajiao's canals\|note` | Sticky rice wrapped in bamboo leaves | 粽叶包着的糯米 |
| `idea\|shanghai\|Hongshao rou in a Shanghainese restaurant\|title` | Hongshao rou in a Shanghainese restaurant | 本帮菜馆的红烧肉 |
| `idea\|shanghai\|Hongshao rou in a Shanghainese restaurant\|note` | Start with drunken chicken | 先来一份醉鸡 |
| `idea\|shanghai\|Shanghainese dishes at a Bund rooftop restaurant\|title` | Shanghainese dishes at a Bund rooftop restaurant | 外滩屋顶餐厅的本帮菜 |
| `idea\|shanghai\|Shanghainese dishes at a Bund rooftop restaurant\|note` | Ask for a table facing Pudong | 选个面朝浦东的位子 |
| `idea\|shanghai\|Old Shanghai dishes in a French Concession villa\|title` | Old Shanghai dishes in a French Concession villa | 法租界老洋房里的老上海菜 |
| `idea\|shanghai\|Old Shanghai dishes in a French Concession villa\|note` | Book ahead on weekends | 周末建议提前预订 |
| `idea\|shanghai\|Hot pot with a split spicy and mild broth\|title` | Hot pot with a split spicy and mild broth | 一辣一清的鸳鸯火锅 |
| `idea\|shanghai\|Hot pot with a split spicy and mild broth\|note` | Order lamb, tofu and greens | 点羊肉、豆腐和青菜 |
| `idea\|shanghai\|Lamb skewers at a late-night shaokao spot\|title` | Lamb skewers at a late-night shaokao spot | 深夜烧烤店的羊肉串 |
| `idea\|shanghai\|Lamb skewers at a late-night shaokao spot\|note` | Dusted with cumin and chili | 撒上孜然和辣椒面 |
| `idea\|shanghai\|A restaurant high in a Pudong skyscraper\|title` | A restaurant high in a Pudong skyscraper | 浦东摩天楼高层的餐厅 |
| `idea\|shanghai\|A restaurant high in a Pudong skyscraper\|note` | Book a window table | 预订靠窗的位子 |
| `idea\|shanghai\|Hairy crab in season\|title` | Hairy crab in season | 当季大闸蟹 |
| `idea\|shanghai\|Hairy crab in season\|note` | Shanghai's autumn treat | 上海人的秋日美味 |
| `idea\|shenzhen\|Sunrise in Lianhuashan Park\|title` | Sunrise in Lianhuashan Park | 莲花山公园看日出 |
| `idea\|shenzhen\|Sunrise in Lianhuashan Park\|note` | Deng Xiaoping's statue tops the hill | 山顶立着邓小平铜像 |
| `idea\|shenzhen\|Day trip to Dapeng Fortress and Xichong Beach\|title` | Day trip to Dapeng Fortress and Xichong Beach | 大鹏所城和西涌海滩一日游 |
| `idea\|shenzhen\|Day trip to Dapeng Fortress and Xichong Beach\|note` | About 90 minutes east by car | 往东开车约 90 分钟 |
| `idea\|shenzhen\|Splendid China Folk Village\|title` | Splendid China Folk Village | 锦绣中华民俗村 |
| `idea\|shenzhen\|Huaqiangbei's electronics markets\|title` | Huaqiangbei's electronics markets | 华强北电子市场 |
| `idea\|shenzhen\|Shenzhen Museum at the Civic Center\|title` | Shenzhen Museum at the Civic Center | 市民中心的深圳博物馆 |
| `idea\|shenzhen\|Shenzhen Museum at the Civic Center\|note` | The story of the reform years | 讲述改革开放的历程 |
| `idea\|shenzhen\|Shenzhen Bay Park by bike\|title` | Shenzhen Bay Park by bike | 骑车逛深圳湾公园 |
| `idea\|shenzhen\|Window of the World's miniature landmarks\|title` | Window of the World's miniature landmarks | 世界之窗的微缩地标 |
| `idea\|shenzhen\|Dafen Oil Painting Village\|title` | Dafen Oil Painting Village | 大芬油画村 |
| `idea\|shenzhen\|Dameisha Beach\|title` | Dameisha Beach | 大梅沙海滩 |
| `idea\|shenzhen\|Ping An Finance Centre's sky deck at dusk\|title` | Ping An Finance Centre's sky deck at dusk | 黄昏登平安金融中心观光层 |
| `idea\|shenzhen\|Dongmen's pedestrian streets at night\|title` | Dongmen's pedestrian streets at night | 夜逛东门步行街 |
| `idea\|shenzhen\|Sea World Shekou at night\|title` | Sea World Shekou at night | 夜游蛇口海上世界 |
| `idea\|shenzhen\|Dim sum and tea in a Cantonese teahouse\|title` | Dim sum and tea in a Cantonese teahouse | 粤式茶楼的点心和热茶 |
| `idea\|shenzhen\|Dim sum and tea in a Cantonese teahouse\|note` | Har gow, siu mai and a pot of tea | 虾饺、烧卖，再来一壶茶 |
| `idea\|shenzhen\|Cheung fun, steamed rice noodle rolls\|title` | Cheung fun, steamed rice noodle rolls | 现蒸肠粉 |
| `idea\|shenzhen\|Cheung fun, steamed rice noodle rolls\|note` | Shrimp or beef, with sweet soy | 虾仁或牛肉，淋上甜豉油 |
| `idea\|shenzhen\|Century egg and pork congee\|title` | Century egg and pork congee | 皮蛋瘦肉粥 |
| `idea\|shenzhen\|Century egg and pork congee\|note` | With a youtiao to dip | 配根油条蘸着吃 |
| `idea\|shenzhen\|Coffee and pastries at an OCT Loft café\|title` | Coffee and pastries at an OCT Loft café | OCT Loft 咖啡馆的咖啡和糕点 |
| `idea\|shenzhen\|Street snacks in Dongmen's old market lanes\|title` | Street snacks in Dongmen's old market lanes | 东门老街市巷子里的小吃 |
| `idea\|shenzhen\|Street snacks in Dongmen's old market lanes\|note` | Fish balls, skewers and sweets | 鱼丸、烤串和甜品 |
| `idea\|shenzhen\|Roast goose over rice at a siu mei shop\|title` | Roast goose over rice at a siu mei shop | 烧腊店的烧鹅饭 |
| `idea\|shenzhen\|Roast goose over rice at a siu mei shop\|note` | Add a little char siu | 再加点叉烧 |
| `idea\|shenzhen\|Wonton noodles in a Cantonese noodle shop\|title` | Wonton noodles in a Cantonese noodle shop | 粤式面馆的云吞面 |
| `idea\|shenzhen\|Wonton noodles in a Cantonese noodle shop\|note` | Thin egg noodles, shrimp wontons | 细蛋面配鲜虾云吞 |
| `idea\|shenzhen\|Clay pot rice with Chinese sausage\|title` | Clay pot rice with Chinese sausage | 腊肠煲仔饭 |
| `idea\|shenzhen\|Clay pot rice with Chinese sausage\|note` | Scrape up the crispy bottom | 别忘了刮锅巴 |
| `idea\|shenzhen\|Hakka salt-baked chicken in a Futian restaurant\|title` | Hakka salt-baked chicken in a Futian restaurant | 福田客家菜馆的盐焗鸡 |
| `idea\|shenzhen\|Hakka salt-baked chicken in a Futian restaurant\|note` | With stuffed tofu on the side | 再配一份客家酿豆腐 |
| `idea\|shenzhen\|Cafés and noodle bars in OCT Loft\|title` | Cafés and noodle bars in OCT Loft | OCT Loft 里的咖啡馆和面馆 |
| `idea\|shenzhen\|Cafés and noodle bars in OCT Loft\|note` | Between the galleries | 就在画廊之间 |
| `idea\|shenzhen\|Fresh seafood in Dapeng's fishing villages\|title` | Fresh seafood in Dapeng's fishing villages | 大鹏渔村的生猛海鲜 |
| `idea\|shenzhen\|Fresh seafood in Dapeng's fishing villages\|note` | Pick it from the tanks | 从水箱里现挑 |
| `idea\|shenzhen\|Seafood picked live from the tanks in Shekou\|title` | Seafood picked live from the tanks in Shekou | 蛇口现捞现做的海鲜 |
| `idea\|shenzhen\|Seafood picked live from the tanks in Shekou\|note` | They cook it the way you ask | 想怎么做就怎么做 |
| `idea\|shenzhen\|Chaoshan beef hot pot in Futian\|title` | Chaoshan beef hot pot in Futian | 福田的潮汕牛肉火锅 |
| `idea\|shenzhen\|Chaoshan beef hot pot in Futian\|note` | Fresh-cut beef, cooked for seconds | 现切牛肉，涮几秒就熟 |
| `idea\|shenzhen\|Garlic grilled oysters at a late-night stall\|title` | Garlic grilled oysters at a late-night stall | 深夜大排档的蒜蓉烤生蚝 |
| `idea\|shenzhen\|Garlic grilled oysters at a late-night stall\|note` | Shenzhen's Shajing oysters are famous | 深圳沙井蚝远近闻名 |
| `idea\|shenzhen\|Steamed fish and greens in a Cantonese restaurant\|title` | Steamed fish and greens in a Cantonese restaurant | 粤菜馆的清蒸鱼和时蔬 |
| `idea\|shenzhen\|Steamed fish and greens in a Cantonese restaurant\|note` | Ginger, scallion and soy | 姜葱配豉油 |
| `idea\|shenzhen\|Spicy Hunan dishes, a Shenzhen favorite\|title` | Spicy Hunan dishes, a Shenzhen favorite | 香辣湘菜，深圳人的心头好 |
| `idea\|shenzhen\|Spicy Hunan dishes, a Shenzhen favorite\|note` | Order the chili fish head | 点一份剁椒鱼头 |
| `idea\|cancun\|Sunrise swim at Playa Delfines\|title` | Sunrise swim at Playa Delfines | 日出时在海豚海滩游泳 |
| `idea\|cancun\|Day trip to Chichén Itzá\|title` | Day trip to Chichén Itzá | 奇琴伊察一日游 |
| `idea\|cancun\|Day trip to Chichén Itzá\|note` | Arrive early, before the tour buses | 赶在旅游大巴之前到 |
| `idea\|cancun\|Day trip to Tulum's ruins by the sea\|title` | Day trip to Tulum's ruins by the sea | 图卢姆海边遗址一日游 |
| `idea\|cancun\|Day trip to Tulum's ruins by the sea\|note` | Pair it with a cenote swim | 顺便去天然井游个泳 |
| `idea\|cancun\|Isla Mujeres by ferry\|title` | Isla Mujeres by ferry | 乘渡轮去女人岛 |
| `idea\|cancun\|Swim with whale sharks\|title` | Swim with whale sharks | 与鲸鲨同游 |
| `idea\|cancun\|Snorkel the reef at Puerto Morelos\|title` | Snorkel the reef at Puerto Morelos | 在莫雷洛斯港的珊瑚礁浮潜 |
| `idea\|cancun\|Swim in a cenote near Puerto Morelos\|title` | Swim in a cenote near Puerto Morelos | 去莫雷洛斯港附近的天然井游泳 |
| `idea\|cancun\|Mercado 28's craft stalls\|title` | Mercado 28's craft stalls | 28 号市场的手工艺品摊 |
| `idea\|cancun\|Snorkel the underwater museum, MUSA\|title` | Snorkel the underwater museum, MUSA | 浮潜游览 MUSA 水下艺术博物馆 |
| `idea\|cancun\|El Rey ruins in the Hotel Zone\|title` | El Rey ruins in the Hotel Zone | 酒店区的埃尔雷伊遗址 |
| `idea\|cancun\|Mayan Museum of Cancún\|title` | Mayan Museum of Cancún | 坎昆玛雅博物馆 |
| `idea\|cancun\|Playa Norte on Isla Mujeres\|title` | Playa Norte on Isla Mujeres | 女人岛的北海滩 |
| `idea\|cancun\|Playa Norte on Isla Mujeres\|note` | Shallow, calm water | 水浅浪静 |
| `idea\|cancun\|Sunset on the lagoon side\|title` | Sunset on the lagoon side | 在潟湖一侧看日落 |
| `idea\|cancun\|Live music on the Hotel Zone strip\|title` | Live music on the Hotel Zone strip | 酒店区大道上的现场音乐 |
| `idea\|cancun\|Huevos motuleños at a Yucatecan café\|note` | Eggs, beans and salsa on tortillas | 玉米饼上铺煎蛋、豆泥和莎莎酱 |
| `idea\|cancun\|Chilaquiles verdes with a fried egg\|title` | Chilaquiles verdes with a fried egg | 绿辣酱玉米片配煎蛋 |
| `idea\|cancun\|Fresh fruit and a licuado at a juice stand\|title` | Fresh fruit and a licuado at a juice stand | 果汁摊的鲜果和果昔 |
| `idea\|cancun\|Fresh fruit and a licuado at a juice stand\|note` | Papaya, mango and pineapple | 木瓜、芒果和菠萝 |
| `idea\|cancun\|Pan dulce and coffee at a Downtown panadería\|title` | Pan dulce and coffee at a Downtown panadería | 市中心面包房的甜面包和咖啡 |
| `idea\|cancun\|Cochinita pibil tacos downtown\|title` | Cochinita pibil tacos downtown | 市中心的尤卡坦慢烤猪肉塔可 |
| `idea\|cancun\|Cochinita pibil tacos downtown\|note` | Sold until it runs out | 卖完即止 |
| `idea\|cancun\|Fish tacos at a beachside stand\|title` | Fish tacos at a beachside stand | 海滩小摊的鱼肉塔可 |
| `idea\|cancun\|Fish tacos at a beachside stand\|note` | With a cold michelada | 配一杯冰镇米切拉达 |
| `idea\|cancun\|Sopa de lima in a Yucatecan restaurant\|title` | Sopa de lima in a Yucatecan restaurant | 尤卡坦餐馆的青柠鸡汤 |
| `idea\|cancun\|Sopa de lima in a Yucatecan restaurant\|note` | Chicken soup with lime and tortilla | 加青柠和玉米饼条的鸡汤 |
| `idea\|cancun\|Shrimp and octopus cóctel at a marisquería\|title` | Shrimp and octopus cóctel at a marisquería | 海鲜馆的墨西哥鲜虾章鱼杯 |
| `idea\|cancun\|Ceviche and tostadas on a Hotel Zone terrace\|title` | Ceviche and tostadas on a Hotel Zone terrace | 酒店区露台上的酸橘汁腌鱼和玉米脆饼 |
| `idea\|cancun\|Tikin xic grilled fish on Isla Mujeres\|note` | Achiote-rubbed, cooked over coals | 抹胭脂树籽酱，炭火烤制 |
| `idea\|cancun\|Yucatecan dishes at a hacienda near Chichén Itzá\|title` | Yucatecan dishes at a hacienda near Chichén Itzá | 奇琴伊察附近庄园里的尤卡坦菜 |
| `idea\|cancun\|Marquesitas and antojitos at Parque de las Palapas\|title` | Marquesitas and antojitos at Parque de las Palapas | 帕拉帕斯公园的脆卷饼和小吃 |
| `idea\|cancun\|Marquesitas and antojitos at Parque de las Palapas\|note` | Liveliest on weekend nights | 周末晚上最热闹 |
| `idea\|cancun\|Panuchos and salbutes at a cenaduría\|note` | Topped with turkey, onion and avocado | 铺上火鸡肉、洋葱和牛油果 |
| `idea\|cancun\|Tacos al pastor at a late-night taquería\|title` | Tacos al pastor at a late-night taquería | 深夜塔可店的牧师塔可 |
| `idea\|cancun\|Tacos al pastor at a late-night taquería\|note` | With pineapple and salsa verde | 配菠萝和绿辣酱 |
| `idea\|cancun\|Poc chuc, citrus-marinated grilled pork\|title` | Poc chuc, citrus-marinated grilled pork | 柑橘腌烤猪肉 |
| `idea\|cancun\|Poc chuc, citrus-marinated grilled pork\|note` | A Yucatecan classic | 尤卡坦经典菜 |
| `idea\|cancun\|Lobster at a lagoon-side Hotel Zone restaurant\|title` | Lobster at a lagoon-side Hotel Zone restaurant | 酒店区潟湖边餐厅的龙虾 |
| `idea\|cancun\|Lobster at a lagoon-side Hotel Zone restaurant\|note` | Book a table for sunset | 订个能看日落的位子 |
| `idea\|cancun\|Seafood on the waterfront in Puerto Morelos\|title` | Seafood on the waterfront in Puerto Morelos | 莫雷洛斯港海滨的海鲜 |
| `idea\|cancun\|Seafood on the waterfront in Puerto Morelos\|note` | By the leaning lighthouse | 就在那座斜灯塔旁 |
| `idea\|los-cabos\|Sunrise walk on Medano Beach\|title` | Sunrise walk on Medano Beach | 梅达诺海滩日出漫步 |
| `idea\|los-cabos\|Boat to El Arco and Lover's Beach\|title` | Boat to El Arco and Lover's Beach | 乘船去拱门岩和情人海滩 |
| `idea\|los-cabos\|Snorkel at Chileno or Santa María Bay\|title` | Snorkel at Chileno or Santa María Bay | 在奇莱诺湾或圣玛丽亚湾浮潜 |
| `idea\|los-cabos\|San José del Cabo's old town and mission church\|title` | San José del Cabo's old town and mission church | 圣何塞德尔卡波的老城和传教会教堂 |
| `idea\|los-cabos\|Day trip to Cabo Pulmo's reef\|title` | Day trip to Cabo Pulmo's reef | 卡波普尔莫珊瑚礁一日游 |
| `idea\|los-cabos\|Day trip to Cabo Pulmo's reef\|note` | A protected reef, two hours away | 受保护的珊瑚礁，车程两小时 |
| `idea\|los-cabos\|The Cabo San Lucas marina's boardwalk\|title` | The Cabo San Lucas marina's boardwalk | 卡波圣卢卡斯游艇港的海滨步道 |
| `idea\|los-cabos\|Whale watching boat\|title` | Whale watching boat | 乘船观鲸 |
| `idea\|los-cabos\|Whale watching boat\|note` | December to April | 12 月至次年 4 月 |
| `idea\|los-cabos\|Beach afternoon at Playa Santa María\|title` | Beach afternoon at Playa Santa María | 在圣玛丽亚海滩度过下午 |
| `idea\|los-cabos\|Todos Santos' galleries and old town\|title` | Todos Santos' galleries and old town | 托多斯桑托斯的画廊和老城 |
| `idea\|los-cabos\|Todos Santos' galleries and old town\|note` | An hour north | 往北一小时车程 |
| `idea\|los-cabos\|Kayak and birdwatch in San José's estuary\|title` | Kayak and birdwatch in San José's estuary | 在圣何塞河口划皮划艇、观鸟 |
| `idea\|los-cabos\|Sunset sail around Land's End\|title` | Sunset sail around Land's End | 日落时乘帆船绕行天涯海角 |
| `idea\|los-cabos\|Art Walk in San José del Cabo\|title` | Art Walk in San José del Cabo | 圣何塞德尔卡波的艺术漫步之夜 |
| `idea\|los-cabos\|Art Walk in San José del Cabo\|note` | On Thursday evenings | 每周四晚上举行 |
| `idea\|los-cabos\|Bars and clubs in downtown Cabo San Lucas\|title` | Bars and clubs in downtown Cabo San Lucas | 卡波圣卢卡斯市中心的酒吧和夜店 |
| `idea\|los-cabos\|Machaca with eggs and flour tortillas\|title` | Machaca with eggs and flour tortillas | 牛肉干丝炒蛋配面粉薄饼 |
| `idea\|los-cabos\|Machaca with eggs and flour tortillas\|note` | Shredded dried beef, a northern staple | 牛肉干丝，墨西哥北部的家常菜 |
| `idea\|los-cabos\|Chilaquiles with eggs and beans\|title` | Chilaquiles with eggs and beans | 辣酱玉米片配鸡蛋和豆泥 |
| `idea\|los-cabos\|Huevos rancheros at a local café\|title` | Huevos rancheros at a local café | 本地小馆的墨西哥牧场煎蛋 |
| `idea\|los-cabos\|Coffee and pastries by San José's plaza\|title` | Coffee and pastries by San José's plaza | 圣何塞广场旁的咖啡和糕点 |
| `idea\|los-cabos\|Fish tacos at a beach stand\|title` | Fish tacos at a beach stand | 海滩小摊的炸鱼塔可 |
| `idea\|los-cabos\|Fish tacos at a beach stand\|note` | Battered, with cabbage and crema | 裹粉油炸，配卷心菜和酸奶油 |
| `idea\|los-cabos\|Ceviche and aguachile at a marisquería\|title` | Ceviche and aguachile at a marisquería | 海鲜馆的酸橘汁腌鱼和青柠辣汁虾 |
| `idea\|los-cabos\|Baked chocolate clams, a Baja specialty\|title` | Baked chocolate clams, a Baja specialty | 烤巧克力蛤，下加州特色 |
| `idea\|los-cabos\|Ceviche at a Medano Beach club\|title` | Ceviche at a Medano Beach club | 梅达诺海滩俱乐部的酸橘汁腌鱼 |
| `idea\|los-cabos\|Ceviche at a Medano Beach club\|note` | Under an umbrella on the sand | 坐在沙滩遮阳伞下 |
| `idea\|los-cabos\|Organic farm cafés in Todos Santos\|title` | Organic farm cafés in Todos Santos | 托多斯桑托斯的有机农场咖啡馆 |
| `idea\|los-cabos\|Fish at a palapa in Cabo Pulmo village\|title` | Fish at a palapa in Cabo Pulmo village | 卡波普尔莫村茅草棚里的鲜鱼 |
| `idea\|los-cabos\|Seafood on the Cabo San Lucas marina\|title` | Seafood on the Cabo San Lucas marina | 卡波圣卢卡斯游艇港的海鲜 |
| `idea\|los-cabos\|Seafood on the Cabo San Lucas marina\|note` | Pick a table by the boats | 挑个靠近船的位子 |
| `idea\|los-cabos\|Pescado zarandeado, grilled butterflied fish\|title` | Pescado zarandeado, grilled butterflied fish | 炭烤开边鱼 |
| `idea\|los-cabos\|Pescado zarandeado, grilled butterflied fish\|note` | Shared, with warm tortillas | 配热玉米饼，大家分着吃 |
| `idea\|los-cabos\|Tacos al pastor at a late-night taquería\|title` | Tacos al pastor at a late-night taquería | 深夜塔可店的牧师塔可 |
| `idea\|los-cabos\|Carne asada tacos at a street stand\|title` | Carne asada tacos at a street stand | 街边摊的烤牛肉塔可 |
| `idea\|los-cabos\|Carne asada tacos at a street stand\|note` | With grilled onions and salsa | 配烤洋葱和莎莎酱 |
| `idea\|los-cabos\|Lobster in a San José del Cabo courtyard\|title` | Lobster in a San José del Cabo courtyard | 圣何塞德尔卡波庭院餐厅的龙虾 |
| `idea\|los-cabos\|Lobster in a San José del Cabo courtyard\|note` | Busy on Art Walk nights | 艺术漫步之夜人很多 |
| `idea\|puerto-vallarta\|Malecón sunrise walk\|title` | Malecón sunrise walk | 海滨大道日出漫步 |
| `idea\|puerto-vallarta\|Boat to Yelapa and its waterfall\|title` | Boat to Yelapa and its waterfall | 乘船去耶拉帕看瀑布 |
| `idea\|puerto-vallarta\|Boat to Yelapa and its waterfall\|note` | Water taxis leave from Los Muertos Pier | 水上出租车从洛斯穆埃尔托斯码头出发 |
| `idea\|puerto-vallarta\|Day trip to Sayulita's surf town\|title` | Day trip to Sayulita's surf town | 萨尤利塔冲浪小镇一日游 |
| `idea\|puerto-vallarta\|Day trip to Sayulita's surf town\|note` | About an hour north | 往北约一小时 |
| `idea\|puerto-vallarta\|Snorkel at Los Arcos\|title` | Snorkel at Los Arcos | 在洛斯阿尔科斯浮潜 |
| `idea\|puerto-vallarta\|Hike up to the Cerro de la Cruz lookout\|title` | Hike up to the Cerro de la Cruz lookout | 徒步登上十字架山观景台 |
| `idea\|puerto-vallarta\|Hike up to the Cerro de la Cruz lookout\|note` | Go early, before the heat | 趁天还不热早点去 |
| `idea\|puerto-vallarta\|Vallarta Botanical Garden\|title` | Vallarta Botanical Garden | 巴亚尔塔植物园 |
| `idea\|puerto-vallarta\|Zip-lining in the Sierra Madre\|title` | Zip-lining in the Sierra Madre | 马德雷山脉高空滑索 |
| `idea\|puerto-vallarta\|Isla Río Cuale's craft market\|title` | Isla Río Cuale's craft market | 夸莱河岛的手工艺品市场 |
| `idea\|puerto-vallarta\|Old town and the Church of Guadalupe\|title` | Old town and the Church of Guadalupe | 老城和瓜达卢佩圣母教堂 |
| `idea\|puerto-vallarta\|The Romantic Zone's galleries\|title` | The Romantic Zone's galleries | 浪漫区的画廊 |
| `idea\|puerto-vallarta\|Whale watching in Banderas Bay\|title` | Whale watching in Banderas Bay | 班德拉斯湾观鲸 |
| `idea\|puerto-vallarta\|Whale watching in Banderas Bay\|note` | December to March | 12 月至次年 3 月 |
| `idea\|puerto-vallarta\|Sunset on the Malecón\|title` | Sunset on the Malecón | 海滨大道看日落 |
| `idea\|puerto-vallarta\|Sunset from the Los Muertos Pier\|title` | Sunset from the Los Muertos Pier | 洛斯穆埃尔托斯码头看日落 |
| `idea\|puerto-vallarta\|Chilaquiles rojos with a fried egg\|title` | Chilaquiles rojos with a fried egg | 红辣酱玉米片配煎蛋 |
| `idea\|puerto-vallarta\|Huevos rancheros with fresh tortillas\|title` | Huevos rancheros with fresh tortillas | 墨西哥牧场煎蛋配现做玉米饼 |
| `idea\|puerto-vallarta\|Fresh fruit and juice from a street stand\|title` | Fresh fruit and juice from a street stand | 街边摊的鲜果和果汁 |
| `idea\|puerto-vallarta\|Fresh fruit and juice from a street stand\|note` | With lime and chili | 撒上青柠汁和辣椒粉 |
| `idea\|puerto-vallarta\|Café de olla and pan dulce in the Romantic Zone\|title` | Café de olla and pan dulce in the Romantic Zone | 浪漫区的陶罐咖啡和甜面包 |
| `idea\|puerto-vallarta\|Fish on a stick on Playa Los Muertos\|title` | Fish on a stick on Playa Los Muertos | 洛斯穆埃尔托斯海滩的烤鱼串 |
| `idea\|puerto-vallarta\|Fish on a stick on Playa Los Muertos\|note` | Pescado embarado, grilled on the sand | 当地特色串烤鱼，就在沙滩上烤 |
| `idea\|puerto-vallarta\|Ceviche tostadas at a marisquería\|title` | Ceviche tostadas at a marisquería | 海鲜馆的酸橘汁腌鱼脆饼 |
| `idea\|puerto-vallarta\|Birria at a local fonda\|title` | Birria at a local fonda | 本地小馆的比里亚炖肉 |
| `idea\|puerto-vallarta\|Birria at a local fonda\|note` | Jalisco's spiced stew | 哈利斯科州的香料炖肉 |
| `idea\|puerto-vallarta\|Tortas ahogadas, a Jalisco favorite\|title` | Tortas ahogadas, a Jalisco favorite | 浸汁三明治，哈利斯科人的最爱 |
| `idea\|puerto-vallarta\|Tortas ahogadas, a Jalisco favorite\|note` | Drowned in tomato and chili sauce | 泡在番茄辣椒酱里 |
| `idea\|puerto-vallarta\|Market stalls by the Río Cuale\|title` | Market stalls by the Río Cuale | 夸莱河边的市场小摊 |
| `idea\|puerto-vallarta\|Market stalls by the Río Cuale\|note` | Pozole and tamales | 玉米肉汤和玉米粽 |
| `idea\|puerto-vallarta\|Grilled fish on the beach in Yelapa\|title` | Grilled fish on the beach in Yelapa | 耶拉帕海滩上的烤鱼 |
| `idea\|puerto-vallarta\|Grilled fish on the beach in Yelapa\|note` | Save room for the pie sold on the sand | 留点肚子尝尝沙滩上卖的派 |
| `idea\|puerto-vallarta\|Fish tacos off Sayulita's plaza\|title` | Fish tacos off Sayulita's plaza | 萨尤利塔广场旁的鱼肉塔可 |
| `idea\|puerto-vallarta\|Tacos al pastor at a Romantic Zone street stand\|title` | Tacos al pastor at a Romantic Zone street stand | 浪漫区街边摊的牧师塔可 |
| `idea\|puerto-vallarta\|Seafood and live music by the Río Cuale\|title` | Seafood and live music by the Río Cuale | 夸莱河边的海鲜和现场音乐 |
| `idea\|puerto-vallarta\|Pescado zarandeado at a beach restaurant\|title` | Pescado zarandeado at a beach restaurant | 海滩餐厅的炭烤开边鱼 |
| `idea\|puerto-vallarta\|Pescado zarandeado at a beach restaurant\|note` | Butterflied fish grilled over coals | 整鱼开边，炭火烤制 |
| `idea\|puerto-vallarta\|Pozole rojo at a neighborhood fonda\|title` | Pozole rojo at a neighborhood fonda | 街坊小馆的红汤玉米肉汤 |
| `idea\|puerto-vallarta\|Molcajete, a sizzling stone bowl of meats\|title` | Molcajete, a sizzling stone bowl of meats | 石钵烤肉，端上桌还滋滋作响 |
| `idea\|honolulu\|Diamond Head crater hike at sunrise\|title` | Diamond Head crater hike at sunrise | 日出时徒步钻石头山火山口 |
| `idea\|honolulu\|Diamond Head crater hike at sunrise\|note` | Reserve an entry time ahead | 提前预约入园时段 |
| `idea\|honolulu\|Sunrise on the Makapuu Point Lighthouse trail\|title` | Sunrise on the Makapuu Point Lighthouse trail | 马卡普乌角灯塔步道看日出 |
| `idea\|honolulu\|Snorkel Hanauma Bay\|title` | Snorkel Hanauma Bay | 恐龙湾浮潜 |
| `idea\|honolulu\|Snorkel Hanauma Bay\|note` | Reserve a time ahead | 提前预约时段 |
| `idea\|honolulu\|Pearl Harbor and the USS Arizona Memorial\|note` | Book the free memorial tickets ahead | 纪念馆门票免费，需提前预订 |
| `idea\|honolulu\|Surf lesson at Waikiki\|title` | Surf lesson at Waikiki | 威基基冲浪课 |
| `idea\|honolulu\|Iolani Palace\|title` | Iolani Palace | 伊奥拉尼王宫 |
| `idea\|honolulu\|Chinatown's lei stands and markets\|title` | Chinatown's lei stands and markets | 唐人街的花环摊和市场 |
| `idea\|honolulu\|North Shore beaches and shrimp trucks\|title` | North Shore beaches and shrimp trucks | 北岸海滩和虾餐车 |
| `idea\|honolulu\|Manoa Falls trail\|title` | Manoa Falls trail | 马诺阿瀑布步道 |
| `idea\|honolulu\|Big-wave watching on the North Shore\|title` | Big-wave watching on the North Shore | 北岸看大浪 |
| `idea\|honolulu\|Sunset at Ala Moana Beach Park\|title` | Sunset at Ala Moana Beach Park | 阿拉莫阿纳海滩公园看日落 |
| `idea\|honolulu\|Sunset sail off Waikiki Beach\|title` | Sunset sail off Waikiki Beach | 威基基海滩日落帆船 |
| `idea\|honolulu\|Sunset sail off Waikiki Beach\|note` | Catamarans launch from the sand | 双体船直接从沙滩出发 |
| `idea\|honolulu\|Live Hawaiian music in Waikiki\|title` | Live Hawaiian music in Waikiki | 威基基的夏威夷现场音乐 |
| `idea\|honolulu\|Loco moco at a local diner\|note` | Rice, a burger patty, egg and gravy | 米饭、汉堡肉饼、煎蛋加肉汁 |
| `idea\|honolulu\|Malasadas from a Portuguese bakery\|title` | Malasadas from a Portuguese bakery | 葡式面包店的马拉萨达甜甜圈 |
| `idea\|honolulu\|Malasadas from a Portuguese bakery\|note` | Sugar-dusted and still warm | 裹满砂糖，还热乎着 |
| `idea\|honolulu\|Spam musubi from a corner store\|note` | A local grab-and-go favorite | 本地人爱买的随手小吃 |
| `idea\|honolulu\|Acai bowl at a juice bar\|title` | Acai bowl at a juice bar | 果汁吧的巴西莓碗 |
| `idea\|honolulu\|Acai bowl at a juice bar\|note` | Topped with fruit and granola | 铺上水果和燕麦脆 |
| `idea\|honolulu\|Macadamia nut pancakes at a Waikiki café\|title` | Macadamia nut pancakes at a Waikiki café | 威基基咖啡馆的夏威夷果松饼 |
| `idea\|honolulu\|Macadamia nut pancakes at a Waikiki café\|note` | Try the coconut syrup | 试试椰子糖浆 |
| `idea\|honolulu\|Poke bowls and mixed plates at a local spot\|title` | Poke bowls and mixed plates at a local spot | 本地小店的波奇饭和混合拼盘 |
| `idea\|honolulu\|Poke bowls and mixed plates at a local spot\|note` | Two scoops rice and mac salad | 两勺米饭配通心粉沙拉 |
| `idea\|honolulu\|Kalua pork and lau lau at a Hawaiian food spot\|title` | Kalua pork and lau lau at a Hawaiian food spot | 夏威夷菜馆的卡鲁瓦烤猪和叶包蒸肉 |
| `idea\|honolulu\|Kalua pork and lau lau at a Hawaiian food spot\|note` | With poi on the side | 配一份芋泥 |
| `idea\|honolulu\|Saimin at a neighborhood noodle shop\|title` | Saimin at a neighborhood noodle shop | 街坊面馆的夏威夷汤面 |
| `idea\|honolulu\|Saimin at a neighborhood noodle shop\|note` | Hawaii's own noodle soup | 夏威夷本土独有的汤面 |
| `idea\|honolulu\|Fresh fish plates on a Waikiki beachfront lanai\|title` | Fresh fish plates on a Waikiki beachfront lanai | 威基基海滨露台的鲜鱼拼盘 |
| `idea\|honolulu\|Fresh fish plates on a Waikiki beachfront lanai\|note` | Ask for the catch of the day | 问问今天的渔获 |
| `idea\|honolulu\|Garlic shrimp from a North Shore truck\|title` | Garlic shrimp from a North Shore truck | 北岸餐车的蒜香虾 |
| `idea\|honolulu\|Garlic shrimp from a North Shore truck\|note` | In Haleiwa or Kahuku | 在哈雷伊瓦或卡胡库 |
| `idea\|honolulu\|Dim sum in a Chinatown restaurant\|title` | Dim sum in a Chinatown restaurant | 唐人街餐馆的点心 |
| `idea\|honolulu\|A luau feast with hula and fire dancing\|title` | A luau feast with hula and fire dancing | 有草裙舞和火舞助兴的夏威夷宴会 |
| `idea\|honolulu\|A luau feast with hula and fire dancing\|note` | Kalua pig cooked in an imu oven | 卡鲁瓦烤猪在地坑窑里烤成 |
| `idea\|honolulu\|Furikake-crusted ahi at a local restaurant\|title` | Furikake-crusted ahi at a local restaurant | 本地餐厅的香松裹金枪鱼 |
| `idea\|honolulu\|Korean barbecue, a Honolulu favorite\|title` | Korean barbecue, a Honolulu favorite | 韩式烤肉，檀香山人的最爱 |
| `idea\|honolulu\|Small plates at a Japanese izakaya\|title` | Small plates at a Japanese izakaya | 日式居酒屋的小菜 |
| `idea\|honolulu\|Small plates at a Japanese izakaya\|note` | Order a few dishes to share | 点几道菜一起分享 |
| `idea\|honolulu\|Ramen in a Waikiki noodle shop\|title` | Ramen in a Waikiki noodle shop | 威基基面馆的拉面 |
| `idea\|bali\|Sunrise trek up Mount Batur\|title` | Sunrise trek up Mount Batur | 巴图尔火山日出徒步 |
| `idea\|bali\|Sunrise trek up Mount Batur\|note` | Pickups around 2 a.m. | 凌晨 2 点左右接人 |
| `idea\|bali\|Jimbaran's fish market at dawn\|title` | Jimbaran's fish market at dawn | 黎明时分的金巴兰鱼市 |
| `idea\|bali\|Tegallalang's rice terraces\|title` | Tegallalang's rice terraces | 德格拉朗梯田 |
| `idea\|bali\|Ubud's Monkey Forest\|title` | Ubud's Monkey Forest | 乌布圣猴森林 |
| `idea\|bali\|Day trip to Nusa Penida's cliffs\|title` | Day trip to Nusa Penida's cliffs | 佩尼达岛悬崖一日游 |
| `idea\|bali\|Day trip to Nusa Penida's cliffs\|note` | Fast boats leave from Sanur | 快艇从沙努尔出发 |
| `idea\|bali\|Tirta Empul's holy springs\|title` | Tirta Empul's holy springs | 圣泉寺的圣泉池 |
| `idea\|bali\|Ubud Palace and market\|title` | Ubud Palace and market | 乌布皇宫和市场 |
| `idea\|bali\|Surf lesson at Kuta or Canggu\|title` | Surf lesson at Kuta or Canggu | 在库塔或仓古上冲浪课 |
| `idea\|bali\|Uluwatu Temple on its cliff\|title` | Uluwatu Temple on its cliff | 悬崖上的乌鲁瓦图神庙 |
| `idea\|bali\|Padang Padang Beach below the cliffs\|title` | Padang Padang Beach below the cliffs | 悬崖下的巴东巴东海滩 |
| `idea\|bali\|Spa afternoon in Ubud\|title` | Spa afternoon in Ubud | 乌布的水疗午后 |
| `idea\|bali\|Campuhan Ridge Walk\|title` | Campuhan Ridge Walk | 坎普汉山脊步道 |
| `idea\|bali\|Campuhan Ridge Walk\|note` | Cooler late in the day | 傍晚走更凉快 |
| `idea\|bali\|Kecak fire dance at Uluwatu\|title` | Kecak fire dance at Uluwatu | 乌鲁瓦图的克差火舞 |
| `idea\|bali\|Sunset at Tanah Lot temple\|title` | Sunset at Tanah Lot temple | 海神庙看日落 |
| `idea\|bali\|Sunset at a Seminyak beach club\|title` | Sunset at a Seminyak beach club | 水明漾海滩俱乐部看日落 |
| `idea\|bali\|Nasi goreng with a fried egg at a warung\|title` | Nasi goreng with a fried egg at a warung | 当地小吃店的印尼炒饭加煎蛋 |
| `idea\|bali\|Black rice pudding with coconut milk\|title` | Black rice pudding with coconut milk | 椰奶黑米甜粥 |
| `idea\|bali\|Black rice pudding with coconut milk\|note` | Bubuh injin, a Balinese classic | 巴厘岛的经典甜品 |
| `idea\|bali\|Bubur ayam, chicken rice porridge\|title` | Bubur ayam, chicken rice porridge | 印尼鸡肉粥 |
| `idea\|bali\|Smoothie bowl at a Canggu café\|title` | Smoothie bowl at a Canggu café | 仓古咖啡馆的思慕雪碗 |
| `idea\|bali\|Smoothie bowl at a Canggu café\|note` | Dragon fruit and coconut | 火龙果加椰子 |
| `idea\|bali\|Babi guling, roast suckling pig, in Ubud\|title` | Babi guling, roast suckling pig, in Ubud | 乌布的巴厘岛烤乳猪 |
| `idea\|bali\|Babi guling, roast suckling pig, in Ubud\|note` | Go early, before it sells out | 早点去，卖完就没了 |
| `idea\|bali\|Nasi campur at a local warung\|title` | Nasi campur at a local warung | 本地小吃店的印尼什锦饭 |
| `idea\|bali\|Nasi campur at a local warung\|note` | Rice with a little of everything | 米饭配上各样小菜 |
| `idea\|bali\|Mie goreng, fried noodles at a warung\|title` | Mie goreng, fried noodles at a warung | 小吃店的印尼炒面 |
| `idea\|bali\|Sate lilit, minced fish on lemongrass sticks\|title` | Sate lilit, minced fish on lemongrass sticks | 香茅签鱼肉沙爹 |
| `idea\|bali\|Sate lilit, minced fish on lemongrass sticks\|note` | A Balinese specialty | 巴厘岛特色 |
| `idea\|bali\|Fresh fish at a cliff-top warung in Uluwatu\|title` | Fresh fish at a cliff-top warung in Uluwatu | 乌鲁瓦图崖顶小馆的鲜鱼 |
| `idea\|bali\|Grilled fish at a Nusa Penida beach warung\|title` | Grilled fish at a Nusa Penida beach warung | 佩尼达岛海滩小馆的烤鱼 |
| `idea\|bali\|Grilled seafood on the sand at Jimbaran Beach\|title` | Grilled seafood on the sand at Jimbaran Beach | 金巴兰海滩的沙滩海鲜烧烤 |
| `idea\|bali\|Grilled seafood on the sand at Jimbaran Beach\|note` | Pick your fish, watch the sunset | 挑好鱼，坐看日落 |
| `idea\|bali\|Crispy duck overlooking Ubud's rice fields\|title` | Crispy duck overlooking Ubud's rice fields | 俯瞰乌布稻田品尝脆皮鸭 |
| `idea\|bali\|Crispy duck overlooking Ubud's rice fields\|note` | Bebek goreng with sambal matah | 印尼炸鸭配巴厘生辣椒酱 |
| `idea\|bali\|Ayam betutu, spiced Balinese chicken\|title` | Ayam betutu, spiced Balinese chicken | 巴厘香料焖鸡 |
| `idea\|bali\|Satay and martabak at a night market\|title` | Satay and martabak at a night market | 夜市的沙爹串和印尼煎饼 |
| `idea\|bali\|Pepes ikan, fish steamed in banana leaf\|title` | Pepes ikan, fish steamed in banana leaf | 蕉叶包蒸鱼 |
| `idea\|bali\|Modern Indonesian dishes in Seminyak\|title` | Modern Indonesian dishes in Seminyak | 水明漾的创意印尼菜 |
| `idea\|bali\|Modern Indonesian dishes in Seminyak\|note` | Book ahead on weekends | 周末建议提前预订 |
| `idea\|phuket\|The Big Buddha at sunrise\|title` | The Big Buddha at sunrise | 日出时的普吉大佛 |
| `idea\|phuket\|Boat to the Phi Phi Islands\|title` | Boat to the Phi Phi Islands | 乘船游皮皮岛 |
| `idea\|phuket\|Boat to the Phi Phi Islands\|note` | Leave early, before the crowds | 早点出发，避开人潮 |
| `idea\|phuket\|Phang Nga Bay and James Bond Island\|title` | Phang Nga Bay and James Bond Island | 攀牙湾和 007 岛 |
| `idea\|phuket\|Swim at Nai Harn Beach\|title` | Swim at Nai Harn Beach | 在奈汉海滩游泳 |
| `idea\|phuket\|Old Phuket Town's Sino-Portuguese streets\|title` | Old Phuket Town's Sino-Portuguese streets | 普吉老镇的中葡风格街道 |
| `idea\|phuket\|Snorkel at Coral Island\|title` | Snorkel at Coral Island | 珊瑚岛浮潜 |
| `idea\|phuket\|Snorkel at Coral Island\|note` | Longtails leave from Rawai Beach | 长尾船从拉威海滩出发 |
| `idea\|phuket\|Phuket Thaihua Museum\|title` | Phuket Thaihua Museum | 普吉泰华博物馆 |
| `idea\|phuket\|Phuket Thaihua Museum\|note` | The island's Chinese and tin-mining past | 讲述岛上华人和锡矿的往事 |
| `idea\|phuket\|Kata or Karon Beach afternoon\|title` | Kata or Karon Beach afternoon | 卡塔或卡伦海滩的午后 |
| `idea\|phuket\|An elephant sanctuary with no riding\|title` | An elephant sanctuary with no riding | 不骑大象的大象保护园 |
| `idea\|phuket\|Wat Chalong temple\|title` | Wat Chalong temple | 查龙寺 |
| `idea\|phuket\|Freedom Beach by longtail from Patong\|title` | Freedom Beach by longtail from Patong | 从芭东乘长尾船去自由海滩 |
| `idea\|phuket\|Khao Rang Hill's view over Phuket Town\|title` | Khao Rang Hill's view over Phuket Town | 在考朗山俯瞰普吉镇 |
| `idea\|phuket\|Sunset at Promthep Cape\|title` | Sunset at Promthep Cape | 神仙半岛看日落 |
| `idea\|phuket\|Phuket Weekend Night Market\|title` | Phuket Weekend Night Market | 普吉周末夜市 |
| `idea\|phuket\|Phuket Weekend Night Market\|note` | Saturday and Sunday evenings | 每周六、周日晚上 |
| `idea\|phuket\|Bangla Road's nightlife in Patong\|title` | Bangla Road's nightlife in Patong | 芭东邦拉路的夜生活 |
| `idea\|phuket\|Dim sum in a Phuket Town tea shop\|title` | Dim sum in a Phuket Town tea shop | 普吉镇茶室的点心 |
| `idea\|phuket\|Dim sum in a Phuket Town tea shop\|note` | Phuket's Hokkien-style morning dim sum | 普吉福建风味的早茶点心 |
| `idea\|phuket\|Khanom jeen with curry\|title` | Khanom jeen with curry | 咖喱泰式米线 |
| `idea\|phuket\|Khanom jeen with curry\|note` | Rice noodles, a Phuket morning favorite | 米线，普吉人早上的最爱 |
| `idea\|phuket\|Roti with curry or condensed milk\|title` | Roti with curry or condensed milk | 印度飞饼蘸咖喱或炼乳 |
| `idea\|phuket\|Roti with curry or condensed milk\|note` | From a Muslim roti stall | 来自穆斯林飞饼摊 |
| `idea\|phuket\|Jok, rice porridge with pork and egg\|title` | Jok, rice porridge with pork and egg | 泰式猪肉鸡蛋粥 |
| `idea\|phuket\|Jok, rice porridge with pork and egg\|note` | Add ginger and white pepper | 加点姜丝和白胡椒 |
| `idea\|phuket\|Pad thai and som tam at a beach shack\|title` | Pad thai and som tam at a beach shack | 海滩小棚屋的泰式炒河粉和青木瓜沙拉 |
| `idea\|phuket\|Mee hokkien, Phuket's yellow noodles\|title` | Mee hokkien, Phuket's yellow noodles | 普吉福建黄面 |
| `idea\|phuket\|Mee hokkien, Phuket's yellow noodles\|note` | Stir-fried or in soup | 炒的或汤的都有 |
| `idea\|phuket\|Khao man gai, Hainanese chicken rice\|title` | Khao man gai, Hainanese chicken rice | 海南鸡饭 |
| `idea\|phuket\|Gaeng som, a sour southern fish curry\|title` | Gaeng som, a sour southern fish curry | 泰南酸咖喱鱼 |
| `idea\|phuket\|Gaeng som, a sour southern fish curry\|note` | Ask for it mild if you're unsure | 拿不准就要微辣 |
| `idea\|phuket\|Seafood from Rawai's market stalls\|title` | Seafood from Rawai's market stalls | 拉威市场摊位的海鲜 |
| `idea\|phuket\|Seafood from Rawai's market stalls\|note` | Buy it, then have it cooked next door | 买好后拿到隔壁加工 |
| `idea\|phuket\|Thai dishes at a Ton Sai Bay restaurant\|title` | Thai dishes at a Ton Sai Bay restaurant | 通赛湾餐厅的泰国菜 |
| `idea\|phuket\|Thai dishes at a Ton Sai Bay restaurant\|note` | On Phi Phi Don | 在大皮皮岛 |
| `idea\|phuket\|Moo hong at a Phuket Town restaurant\|title` | Moo hong at a Phuket Town restaurant | 普吉镇餐馆的普吉卤肉 |
| `idea\|phuket\|Moo hong at a Phuket Town restaurant\|note` | Braised pork belly, a Phuket dish | 卤五花肉，普吉名菜 |
| `idea\|phuket\|Seafood by the water at Chalong Pier\|title` | Seafood by the water at Chalong Pier | 查龙码头水边的海鲜 |
| `idea\|phuket\|Tom yum goong at a local restaurant\|title` | Tom yum goong at a local restaurant | 本地餐馆的冬阴功汤 |
| `idea\|phuket\|Tom yum goong at a local restaurant\|note` | Spicy and sour prawn soup | 酸辣大虾汤 |
| `idea\|phuket\|Gai yang and som tam, Isaan style\|title` | Gai yang and som tam, Isaan style | 伊桑风味烤鸡和青木瓜沙拉 |
| `idea\|phuket\|Gai yang and som tam, Isaan style\|note` | Grilled chicken with papaya salad | 烤鸡配木瓜沙拉 |
| `idea\|phuket\|Massaman curry at a family-run restaurant\|title` | Massaman curry at a family-run restaurant | 家庭小馆的马沙文咖喱 |
| `idea\|rio-de-janeiro\|Christ the Redeemer by the cog train\|title` | Christ the Redeemer by the cog train | 乘齿轨火车去看救世基督像 |
| `idea\|rio-de-janeiro\|Christ the Redeemer by the cog train\|note` | Early trains are the least crowded | 早班车人最少 |
| `idea\|rio-de-janeiro\|Botanical Garden\|title` | Botanical Garden | 里约植物园 |
| `idea\|rio-de-janeiro\|Tijuca Forest's waterfalls\|title` | Tijuca Forest's waterfalls | 蒂茹卡森林的瀑布 |
| `idea\|rio-de-janeiro\|Selarón Steps and Lapa\|title` | Selarón Steps and Lapa | 塞勒隆阶梯和拉帕 |
| `idea\|rio-de-janeiro\|Copacabana Fort's museum and sea views\|title` | Copacabana Fort's museum and sea views | 科帕卡巴纳要塞的博物馆和海景 |
| `idea\|rio-de-janeiro\|Copacabana and Ipanema beaches\|title` | Copacabana and Ipanema beaches | 科帕卡巴纳和伊帕内玛海滩 |
| `idea\|rio-de-janeiro\|Sugarloaf Mountain cable car\|title` | Sugarloaf Mountain cable car | 面包山缆车 |
| `idea\|rio-de-janeiro\|Santa Teresa's tram and studios\|title` | Santa Teresa's tram and studios | 圣特雷莎的有轨电车和艺术工作室 |
| `idea\|rio-de-janeiro\|Museum of Tomorrow on the waterfront\|title` | Museum of Tomorrow on the waterfront | 海滨的明日博物馆 |
| `idea\|rio-de-janeiro\|Sunset from Sugarloaf\|title` | Sunset from Sugarloaf | 面包山看日落 |
| `idea\|rio-de-janeiro\|Caipirinhas at a Copacabana beach kiosk at dusk\|title` | Caipirinhas at a Copacabana beach kiosk at dusk | 黄昏在科帕卡巴纳海滩小亭喝卡琵莉亚 |
| `idea\|rio-de-janeiro\|Samba in Lapa\|title` | Samba in Lapa | 拉帕的桑巴 |
| `idea\|rio-de-janeiro\|Carnival parade at the Sambadrome\|title` | Carnival parade at the Sambadrome | 桑巴大道的狂欢节游行 |
| `idea\|rio-de-janeiro\|Pão de queijo and a cafezinho at a padaria\|title` | Pão de queijo and a cafezinho at a padaria | 面包店的奶酪面包球和小杯咖啡 |
| `idea\|rio-de-janeiro\|Pão de queijo and a cafezinho at a padaria\|note` | Cheese bread and strong coffee | 奶酪面包配浓咖啡 |
| `idea\|rio-de-janeiro\|Açaí na tigela at a juice bar\|title` | Açaí na tigela at a juice bar | 果汁吧的巴西莓碗 |
| `idea\|rio-de-janeiro\|Açaí na tigela at a juice bar\|note` | With granola and banana | 加燕麦脆和香蕉 |
| `idea\|rio-de-janeiro\|Fresh juice and a misto quente at a lanchonete\|title` | Fresh juice and a misto quente at a lanchonete | 小吃店的鲜榨果汁和热三明治 |
| `idea\|rio-de-janeiro\|Fresh juice and a misto quente at a lanchonete\|note` | A toasted ham and cheese sandwich | 烤火腿奶酪三明治 |
| `idea\|rio-de-janeiro\|Coffee and pastries at an Ipanema bakery\|title` | Coffee and pastries at an Ipanema bakery | 伊帕内玛面包店的咖啡和糕点 |
| `idea\|rio-de-janeiro\|Feijoada with caipirinhas at a boteco\|title` | Feijoada with caipirinhas at a boteco | 小酒馆的黑豆炖肉配卡琵莉亚 |
| `idea\|rio-de-janeiro\|Feijoada with caipirinhas at a boteco\|note` | Traditionally on Saturdays | 传统上周六吃 |
| `idea\|rio-de-janeiro\|Prato feito at a lanchonete\|title` | Prato feito at a lanchonete | 小吃店的巴西家常拼盘 |
| `idea\|rio-de-janeiro\|Prato feito at a lanchonete\|note` | Rice, beans, meat and salad | 米饭、豆子、肉和沙拉 |
| `idea\|rio-de-janeiro\|Pastéis and sugarcane juice at a street market\|title` | Pastéis and sugarcane juice at a street market | 街市的炸馅饼和甘蔗汁 |
| `idea\|rio-de-janeiro\|Pastéis and sugarcane juice at a street market\|note` | Fried pastries, fresh caldo de cana | 炸馅饼配现榨甘蔗汁 |
| `idea\|rio-de-janeiro\|Moqueca at a Copacabana restaurant\|title` | Moqueca at a Copacabana restaurant | 科帕卡巴纳餐厅的巴西炖鱼锅 |
| `idea\|rio-de-janeiro\|Moqueca at a Copacabana restaurant\|note` | Fish stewed in coconut milk | 椰奶炖鱼 |
| `idea\|rio-de-janeiro\|Confeitaria Colombo's Belle Époque tea room\|title` | Confeitaria Colombo's Belle Époque tea room | 哥伦布糕点店的美好年代茶室 |
| `idea\|rio-de-janeiro\|Confeitaria Colombo's Belle Époque tea room\|note` | Open since 1894 | 1894 年开业至今 |
| `idea\|rio-de-janeiro\|Grilled meats at a rodízio churrascaria\|title` | Grilled meats at a rodízio churrascaria | 巴西烤肉店的轮番上桌烤肉 |
| `idea\|rio-de-janeiro\|Grilled meats at a rodízio churrascaria\|note` | Flip your card to green for more | 把卡片翻到绿色，就会继续上肉 |
| `idea\|rio-de-janeiro\|Galeto, spit-roasted young chicken\|title` | Galeto, spit-roasted young chicken | 叉烤童子鸡 |
| `idea\|rio-de-janeiro\|Galeto, spit-roasted young chicken\|note` | At a galeteria counter | 在烤鸡店的吧台吃 |
| `idea\|rio-de-janeiro\|Bobó de camarão, shrimp in cassava cream\|title` | Bobó de camarão, shrimp in cassava cream | 木薯奶油烩虾 |
| `idea\|rio-de-janeiro\|Chopp and petiscos at a Copacabana boteco\|title` | Chopp and petiscos at a Copacabana boteco | 科帕卡巴纳小酒馆的生啤和下酒菜 |
| `idea\|rio-de-janeiro\|Chopp and petiscos at a Copacabana boteco\|note` | Share bolinhos de bacalhau | 一起分享鳕鱼丸 |
| `idea\|rio-de-janeiro\|Beer and bolinhos on the Urca sea wall\|title` | Beer and bolinhos on the Urca sea wall | 乌尔卡海堤上的啤酒和炸丸子 |
| `idea\|rio-de-janeiro\|Beer and bolinhos on the Urca sea wall\|note` | Locals sit on the wall at sunset | 日落时当地人都坐在堤上 |
| `idea\|rio-de-janeiro\|Petiscos at a Lapa bar before the samba\|title` | Petiscos at a Lapa bar before the samba | 桑巴开场前在拉帕酒吧吃小菜 |
| `idea\|sydney\|Bondi to Coogee coastal walk at sunrise\|title` | Bondi to Coogee coastal walk at sunrise | 日出时走邦迪到库吉的海岸步道 |
| `idea\|sydney\|Sydney Opera House tour\|title` | Sydney Opera House tour | 悉尼歌剧院导览 |
| `idea\|sydney\|Royal Botanic Garden to Mrs Macquarie's Chair\|title` | Royal Botanic Garden to Mrs Macquarie's Chair | 从皇家植物园走到麦考利夫人座椅 |
| `idea\|sydney\|Day trip to the Blue Mountains\|title` | Day trip to the Blue Mountains | 蓝山一日游 |
| `idea\|sydney\|Day trip to the Blue Mountains\|note` | Trains run from Central to Katoomba | 火车从中央车站开往卡通巴 |
| `idea\|sydney\|The Rocks' laneways and markets\|title` | The Rocks' laneways and markets | 岩石区的小巷和市集 |
| `idea\|sydney\|The Rocks' laneways and markets\|note` | The market runs on weekends | 市集周末开放 |
| `idea\|sydney\|Ferry to Manly\|title` | Ferry to Manly | 乘渡轮去曼利 |
| `idea\|sydney\|Swim at Bondi Beach\|title` | Swim at Bondi Beach | 在邦迪海滩游泳 |
| `idea\|sydney\|Swim at Bondi Beach\|note` | Swim between the flags | 在两面旗帜之间游泳 |
| `idea\|sydney\|Taronga Zoo by ferry\|title` | Taronga Zoo by ferry | 乘渡轮去塔龙加动物园 |
| `idea\|sydney\|Art Gallery of New South Wales\|title` | Art Gallery of New South Wales | 新南威尔士州美术馆 |
| `idea\|sydney\|Australian National Maritime Museum\|title` | Australian National Maritime Museum | 澳大利亚国家海事博物馆 |
| `idea\|sydney\|Harbour Bridge climb at dusk\|title` | Harbour Bridge climb at dusk | 黄昏攀登海港大桥 |
| `idea\|sydney\|New Year's Eve fireworks on the harbour\|title` | New Year's Eve fireworks on the harbour | 悉尼港的跨年烟花 |
| `idea\|sydney\|A show at the Sydney Opera House\|title` | A show at the Sydney Opera House | 在悉尼歌剧院看一场演出 |
| `idea\|sydney\|Smashed avocado on toast at a café\|title` | Smashed avocado on toast at a café | 咖啡馆的牛油果泥吐司 |
| `idea\|sydney\|Smashed avocado on toast at a café\|note` | Order a flat white with it | 再点一杯澳白 |
| `idea\|sydney\|Bacon and egg roll at a corner café\|title` | Bacon and egg roll at a corner café | 街角咖啡馆的培根煎蛋面包 |
| `idea\|sydney\|Bacon and egg roll at a corner café\|note` | With barbecue sauce | 加烧烤酱 |
| `idea\|sydney\|Ricotta hotcakes at a Bondi café\|title` | Ricotta hotcakes at a Bondi café | 邦迪咖啡馆的瑞可塔松饼 |
| `idea\|sydney\|Fish and chips on the sand at Watsons Bay\|title` | Fish and chips on the sand at Watsons Bay | 屈臣氏湾沙滩上的炸鱼薯条 |
| `idea\|sydney\|Fish and chips on the sand at Watsons Bay\|note` | Guard them from the seagulls | 小心海鸥来抢 |
| `idea\|sydney\|A meat pie from a corner bakery\|title` | A meat pie from a corner bakery | 街角面包店的肉派 |
| `idea\|sydney\|A meat pie from a corner bakery\|note` | With tomato sauce | 配番茄酱 |
| `idea\|sydney\|Banh mi from a Vietnamese bakery\|title` | Banh mi from a Vietnamese bakery | 越南面包店的越式法棍 |
| `idea\|sydney\|Sushi hand rolls from a Japanese takeaway\|title` | Sushi hand rolls from a Japanese takeaway | 日式外卖店的手卷寿司 |
| `idea\|sydney\|Harbour-side plates under the Opera House\|title` | Harbour-side plates under the Opera House | 歌剧院脚下的港湾美食 |
| `idea\|sydney\|Harbour-side plates under the Opera House\|note` | Sit by the water | 坐在水边 |
| `idea\|sydney\|Sydney rock oysters at the Sydney Fish Market\|title` | Sydney rock oysters at the Sydney Fish Market | 悉尼鱼市场的悉尼岩蚝 |
| `idea\|sydney\|Pies and cafés on Katoomba's main street\|title` | Pies and cafés on Katoomba's main street | 卡通巴主街的肉派和咖啡馆 |
| `idea\|sydney\|Seafood by the water at Darling Harbour\|title` | Seafood by the water at Darling Harbour | 达令港水边的海鲜 |
| `idea\|sydney\|Modern Australian with an Opera House view\|title` | Modern Australian with an Opera House view | 看得见歌剧院的现代澳洲菜 |
| `idea\|sydney\|Modern Australian with an Opera House view\|note` | Book ahead for a window table | 提前预订靠窗的位子 |
| `idea\|sydney\|Pub classics in one of The Rocks' old pubs\|title` | Pub classics in one of The Rocks' old pubs | 岩石区老酒吧的经典酒吧菜 |
| `idea\|sydney\|Pub classics in one of The Rocks' old pubs\|note` | Some date from the 1840s | 有的始建于 1840 年代 |
| `idea\|sydney\|Chicken parmigiana at a corner pub\|title` | Chicken parmigiana at a corner pub | 街角酒吧的意式芝士鸡排 |
| `idea\|sydney\|Thai curries and noodles at a local Thai spot\|title` | Thai curries and noodles at a local Thai spot | 本地泰国小馆的咖喱和炒粉 |
| `idea\|sydney\|Thai curries and noodles at a local Thai spot\|note` | Sydney's Thai food is a local favorite | 悉尼的泰国菜很受本地人喜爱 |
| `idea\|sydney\|Grilled barramundi at a seafood restaurant\|title` | Grilled barramundi at a seafood restaurant | 海鲜餐厅的烤尖吻鲈 |
| `idea\|barcelona\|Barceloneta beach at sunrise\|title` | Barceloneta beach at sunrise | 日出时的巴塞罗内塔海滩 |
| `idea\|barcelona\|Sagrada Família\|title` | Sagrada Família | 圣家堂 |
| `idea\|barcelona\|Sagrada Família\|note` | Book ahead | 建议提前预订 |
| `idea\|barcelona\|Day trip to Montserrat's mountain monastery\|title` | Day trip to Montserrat's mountain monastery | 蒙特塞拉特山间修道院一日游 |
| `idea\|barcelona\|Day trip to Montserrat's mountain monastery\|note` | Trains leave from Plaça d'Espanya | 火车从西班牙广场出发 |
| `idea\|barcelona\|Park Güell\|title` | Park Güell | 奎尔公园 |
| `idea\|barcelona\|Park Güell\|note` | Book a timed ticket | 预订分时段门票 |
| `idea\|barcelona\|The Gothic Quarter and the cathedral\|title` | The Gothic Quarter and the cathedral | 哥特区和大教堂 |
| `idea\|barcelona\|Palau de la Música Catalana tour\|title` | Palau de la Música Catalana tour | 加泰罗尼亚音乐宫导览 |
| `idea\|barcelona\|Santa Maria del Mar basilica\|title` | Santa Maria del Mar basilica | 海上圣母圣殿 |
| `idea\|barcelona\|Palau Güell, Gaudí's early mansion\|title` | Palau Güell, Gaudí's early mansion | 奎尔宫，高迪早期设计的宅邸 |
| `idea\|barcelona\|Casa Batlló and Passeig de Gràcia\|title` | Casa Batlló and Passeig de Gràcia | 巴特罗之家和格拉西亚大道 |
| `idea\|barcelona\|La Pedrera's rooftop chimneys\|title` | La Pedrera's rooftop chimneys | 米拉之家的屋顶烟囱 |
| `idea\|barcelona\|Picasso Museum\|title` | Picasso Museum | 毕加索博物馆 |
| `idea\|barcelona\|Montjuïc's castle and gardens\|title` | Montjuïc's castle and gardens | 蒙锥克城堡和花园 |
| `idea\|barcelona\|Sunset from the Bunkers del Carmel\|title` | Sunset from the Bunkers del Carmel | 在卡梅尔碉堡看日落 |
| `idea\|barcelona\|The Magic Fountain of Montjuïc\|title` | The Magic Fountain of Montjuïc | 蒙锥克魔幻喷泉 |
| `idea\|barcelona\|A flamenco show near Plaça Reial\|title` | A flamenco show near Plaça Reial | 皇家广场附近的弗拉门戈表演 |
| `idea\|barcelona\|Cocktail bars round El Born's Passeig del Born\|title` | Cocktail bars round El Born's Passeig del Born | 博恩区博恩大道一带的鸡尾酒吧 |
| `idea\|barcelona\|Fresh juice and a counter-bar plate at La Boqueria\|title` | Fresh juice and a counter-bar plate at La Boqueria | 博盖利亚市场吧台的鲜果汁和小菜 |
| `idea\|barcelona\|Fresh juice and a counter-bar plate at La Boqueria\|note` | Go early, before the crowds | 早点去，避开人潮 |
| `idea\|barcelona\|Pa amb tomàquet and a cortado at a bar\|title` | Pa amb tomàquet and a cortado at a bar | 酒吧的番茄面包和可塔朵咖啡 |
| `idea\|barcelona\|Pa amb tomàquet and a cortado at a bar\|note` | Bread rubbed with tomato and oil | 面包抹上番茄和橄榄油 |
| `idea\|barcelona\|Café con leche and a croissant at a forn\|title` | Café con leche and a croissant at a forn | 面包坊的牛奶咖啡和羊角面包 |
| `idea\|barcelona\|A slice of tortilla de patatas at a bar\|title` | A slice of tortilla de patatas at a bar | 酒吧里的一块西班牙土豆蛋饼 |
| `idea\|barcelona\|Churros and thick hot chocolate on Carrer de Petritxol\|note` | At one of its old granjas | 去街上的老字号甜品店 |
| `idea\|barcelona\|Tapas and vermouth in El Born\|title` | Tapas and vermouth in El Born | 博恩区的小吃和味美思 |
| `idea\|barcelona\|Tapas and vermouth in El Born\|note` | Patatas bravas and bombas | 辣酱土豆和炸土豆肉丸 |
| `idea\|barcelona\|Menú del día at a neighborhood restaurant\|title` | Menú del día at a neighborhood restaurant | 街坊餐馆的每日套餐 |
| `idea\|barcelona\|Menú del día at a neighborhood restaurant\|note` | Three courses with wine or water | 三道菜，配葡萄酒或水 |
| `idea\|barcelona\|Bocadillo de jamón at a bar\|title` | Bocadillo de jamón at a bar | 酒吧的火腿长棍三明治 |
| `idea\|barcelona\|Fideuà, noodles cooked like a paella\|title` | Fideuà, noodles cooked like a paella | 海鲜细面，做法像海鲜饭 |
| `idea\|barcelona\|Fideuà, noodles cooked like a paella\|note` | With allioli | 配蒜泥蛋黄酱 |
| `idea\|barcelona\|Paella or arròs negre by the sea in Barceloneta\|title` | Paella or arròs negre by the sea in Barceloneta | 巴塞罗内塔海边的海鲜饭或墨鱼饭 |
| `idea\|barcelona\|Paella or arròs negre by the sea in Barceloneta\|note` | Locals eat rice dishes at midday | 当地人习惯中午吃米饭类菜 |
| `idea\|barcelona\|Pintxos along Carrer de Blai, below Montjuïc\|title` | Pintxos along Carrer de Blai, below Montjuïc | 蒙锥克山下布莱街的巴斯克串签小吃 |
| `idea\|barcelona\|Cava and late tapas in Gràcia's squares\|title` | Cava and late tapas in Gràcia's squares | 格拉西亚区广场上的卡瓦起泡酒和小吃 |
| `idea\|barcelona\|Cava and late tapas in Gràcia's squares\|note` | Locals eat after 9 p.m. | 当地人晚上 9 点后才吃饭 |
| `idea\|barcelona\|Catalan dishes at an El Born taverna\|title` | Catalan dishes at an El Born taverna | 博恩区小酒馆的加泰罗尼亚菜 |
| `idea\|barcelona\|Catalan dishes at an El Born taverna\|note` | Try botifarra with white beans | 尝尝加泰香肠配白豆 |
| `idea\|barcelona\|Pintxos at a Basque bar\|title` | Pintxos at a Basque bar | 巴斯克酒吧的串签小吃 |
| `idea\|barcelona\|Pintxos at a Basque bar\|note` | You pay by the toothpicks | 按牙签数结账 |
| `idea\|barcelona\|Suquet de peix, Catalan fish stew\|title` | Suquet de peix, Catalan fish stew | 加泰罗尼亚炖鱼 |
| `idea\|barcelona\|Croquetas and jamón at a tapas bar\|title` | Croquetas and jamón at a tapas bar | 小吃吧的可乐饼和火腿 |
| `idea\|barcelona\|Calçots with romesco sauce\|title` | Calçots with romesco sauce | 烤嫩洋葱配罗曼斯科酱 |
| `idea\|barcelona\|Calçots with romesco sauce\|note` | Grilled spring onions, in season | 当季炭烤嫩葱 |
| `idea\|lisbon\|Sunrise at Miradouro da Senhora do Monte\|title` | Sunrise at Miradouro da Senhora do Monte | 山顶圣母观景台看日出 |
| `idea\|lisbon\|Jerónimos Monastery\|title` | Jerónimos Monastery | 热罗尼莫斯修道院 |
| `idea\|lisbon\|Day trip to Sintra's palaces\|title` | Day trip to Sintra's palaces | 辛特拉宫殿一日游 |
| `idea\|lisbon\|Day trip to Sintra's palaces\|note` | Trains from Rossio station | 从罗西奥火车站出发 |
| `idea\|lisbon\|Belém Tower\|title` | Belém Tower | 贝伦塔 |
| `idea\|lisbon\|São Jorge Castle\|title` | São Jorge Castle | 圣乔治城堡 |
| `idea\|lisbon\|Praça do Comércio and the Rua Augusta Arch\|title` | Praça do Comércio and the Rua Augusta Arch | 商业广场和奥古斯塔街凯旋门 |
| `idea\|lisbon\|Tram 28 through Alfama\|title` | Tram 28 through Alfama | 乘 28 路电车穿过阿尔法玛 |
| `idea\|lisbon\|Chiado's cafés and the Bertrand bookshop\|title` | Chiado's cafés and the Bertrand bookshop | 希亚多的咖啡馆和伯特兰书店 |
| `idea\|lisbon\|Chiado's cafés and the Bertrand bookshop\|note` | The world's oldest working bookshop | 世界上仍在营业的最古老书店 |
| `idea\|lisbon\|LX Factory's shops and cafés\|title` | LX Factory's shops and cafés | LX Factory 的小店和咖啡馆 |
| `idea\|lisbon\|Oceanário de Lisboa\|title` | Oceanário de Lisboa | 里斯本海洋馆 |
| `idea\|lisbon\|Sunset at Miradouro de Santa Catarina\|title` | Sunset at Miradouro de Santa Catarina | 圣卡塔琳娜观景台看日落 |
| `idea\|lisbon\|Bairro Alto's bars\|title` | Bairro Alto's bars | 上城区的酒吧 |
| `idea\|lisbon\|Pink Street's bars\|title` | Pink Street's bars | 粉红街的酒吧 |
| `idea\|lisbon\|Santo António festival in the streets\|title` | Santo António festival in the streets | 街头的圣安东尼节 |
| `idea\|lisbon\|Pastéis de nata in Belém\|title` | Pastéis de nata in Belém | 贝伦的葡式蛋挞 |
| `idea\|lisbon\|Pastéis de nata in Belém\|note` | Warm, with cinnamon | 趁热撒上肉桂粉 |
| `idea\|lisbon\|A galão and a tosta mista at a pastelaria\|note` | Milky coffee and a toasted sandwich | 牛奶咖啡配烤三明治 |
| `idea\|lisbon\|Torradas and a meia de leite at a café\|title` | Torradas and a meia de leite at a café | 咖啡馆的厚吐司和半奶咖啡 |
| `idea\|lisbon\|Torradas and a meia de leite at a café\|note` | Thick buttered toast | 抹黄油的厚切吐司 |
| `idea\|lisbon\|A bica and a bolo de arroz at the counter\|title` | A bica and a bolo de arroz at the counter | 站在吧台喝比卡、吃米蛋糕 |
| `idea\|lisbon\|A bica and a bolo de arroz at the counter\|note` | The bica is Lisbon's espresso | 比卡就是里斯本的浓缩咖啡 |
| `idea\|lisbon\|Time Out Market's food stalls\|title` | Time Out Market's food stalls | Time Out 市场的美食摊 |
| `idea\|lisbon\|Time Out Market's food stalls\|note` | Under the old Ribeira market roof | 就在老里贝拉市场的屋顶下 |
| `idea\|lisbon\|Bifanas at a tasca in Baixa\|title` | Bifanas at a tasca in Baixa | 拜沙小馆的猪排包 |
| `idea\|lisbon\|Bifanas at a tasca in Baixa\|note` | Pork in a roll, with mustard | 面包夹猪肉，抹点芥末 |
| `idea\|lisbon\|Bacalhau à Brás at an Alfama tasca\|title` | Bacalhau à Brás at an Alfama tasca | 阿尔法玛小馆的布拉斯鳕鱼 |
| `idea\|lisbon\|Bacalhau à Brás at an Alfama tasca\|note` | Salt cod with eggs and fine fries | 咸鳕鱼炒蛋配细薯条 |
| `idea\|lisbon\|Prato do dia at a neighborhood tasca\|title` | Prato do dia at a neighborhood tasca | 街坊小馆的今日特色菜 |
| `idea\|lisbon\|Prato do dia at a neighborhood tasca\|note` | The day's dish, chalked on a board | 当天的菜，用粉笔写在板上 |
| `idea\|lisbon\|Prego no pão, a garlicky steak sandwich\|title` | Prego no pão, a garlicky steak sandwich | 蒜香牛排面包 |
| `idea\|lisbon\|Frango piri-piri at a churrasqueira\|title` | Frango piri-piri at a churrasqueira | 烤肉店的霹雳霹雳烤鸡 |
| `idea\|lisbon\|Frango piri-piri at a churrasqueira\|note` | Grilled chicken, hot sauce on the side | 烤鸡，辣酱另放 |
| `idea\|lisbon\|Grilled sardines on bread\|title` | Grilled sardines on bread | 面包配烤沙丁鱼 |
| `idea\|lisbon\|Grilled sardines on bread\|note` | In season through the summer | 整个夏天都当季 |
| `idea\|lisbon\|Fado and petiscos in an Alfama tavern\|title` | Fado and petiscos in an Alfama tavern | 阿尔法玛小酒馆的法朵和小菜 |
| `idea\|lisbon\|Fado and petiscos in an Alfama tavern\|note` | Book ahead on weekends | 周末建议提前预订 |
| `idea\|lisbon\|Shellfish and beer at a cervejaria\|title` | Shellfish and beer at a cervejaria | 啤酒屋的贝类海鲜和啤酒 |
| `idea\|lisbon\|Shellfish and beer at a cervejaria\|note` | End with a prego, as locals do | 学当地人，最后来个牛排包 |
| `idea\|lisbon\|Polvo à lagareiro, roast octopus in olive oil\|title` | Polvo à lagareiro, roast octopus in olive oil | 橄榄油烤章鱼 |
| `idea\|lisbon\|Arroz de marisco, seafood rice for two\|title` | Arroz de marisco, seafood rice for two | 双人份葡式海鲜饭 |
| `idea\|lisbon\|Petiscos in Bairro Alto before the bars\|title` | Petiscos in Bairro Alto before the bars | 泡吧前在上城区吃点小菜 |
| `idea\|vancouver\|Stanley Park seawall at sunrise\|title` | Stanley Park seawall at sunrise | 日出时的斯坦利公园海堤 |
| `idea\|vancouver\|Granville Island Public Market\|title` | Granville Island Public Market | 格兰维尔岛公共市场 |
| `idea\|vancouver\|Capilano Suspension Bridge\|title` | Capilano Suspension Bridge | 卡皮拉诺吊桥 |
| `idea\|vancouver\|Day trip to Whistler on the Sea-to-Sky Highway\|title` | Day trip to Whistler on the Sea-to-Sky Highway | 走海天公路去惠斯勒一日游 |
| `idea\|vancouver\|Day trip to Whistler on the Sea-to-Sky Highway\|note` | Two hours north by car or bus | 往北开车或坐巴士两小时 |
| `idea\|vancouver\|Museum of Anthropology at UBC\|title` | Museum of Anthropology at UBC | UBC 人类学博物馆 |
| `idea\|vancouver\|Gastown's cobbled streets\|title` | Gastown's cobbled streets | 煤气镇的鹅卵石街道 |
| `idea\|vancouver\|Lonsdale Quay market by SeaBus\|title` | Lonsdale Quay market by SeaBus | 乘海上巴士去朗斯代尔码头市场 |
| `idea\|vancouver\|Lonsdale Quay market by SeaBus\|note` | The crossing takes about 12 minutes | 航程约 12 分钟 |
| `idea\|vancouver\|Kayak False Creek\|title` | Kayak False Creek | 在福溪划皮划艇 |
| `idea\|vancouver\|Grouse Mountain gondola\|title` | Grouse Mountain gondola | 松鸡山缆车 |
| `idea\|vancouver\|Kitsilano Beach\|title` | Kitsilano Beach | 基斯兰奴海滩 |
| `idea\|vancouver\|Stanley Park's totem poles at Brockton Point\|title` | Stanley Park's totem poles at Brockton Point | 斯坦利公园布罗克顿角的图腾柱 |
| `idea\|vancouver\|Skiing at Whistler or Grouse\|title` | Skiing at Whistler or Grouse | 在惠斯勒或松鸡山滑雪 |
| `idea\|vancouver\|Sunset at English Bay\|title` | Sunset at English Bay | 英吉利湾看日落 |
| `idea\|vancouver\|Gastown's cocktail bars\|title` | Gastown's cocktail bars | 煤气镇的鸡尾酒吧 |
| `idea\|vancouver\|Eggs Benedict at a neighborhood café\|title` | Eggs Benedict at a neighborhood café | 街坊咖啡馆的班尼迪克蛋 |
| `idea\|vancouver\|A flat white and a pastry at a local roaster\|title` | A flat white and a pastry at a local roaster | 本地烘焙咖啡馆的澳白和酥点 |
| `idea\|vancouver\|Dim sum in a Cantonese restaurant\|title` | Dim sum in a Cantonese restaurant | 粤菜酒楼的点心 |
| `idea\|vancouver\|Dim sum in a Cantonese restaurant\|note` | Some of the best outside Asia | 亚洲以外数一数二 |
| `idea\|vancouver\|Bakeries and coffee in the Granville Island market\|title` | Bakeries and coffee in the Granville Island market | 格兰维尔岛市场的面包店和咖啡 |
| `idea\|vancouver\|Sushi at a neighborhood sushi bar\|title` | Sushi at a neighborhood sushi bar | 街坊寿司店的寿司 |
| `idea\|vancouver\|Sushi at a neighborhood sushi bar\|note` | Try a BC roll, with salmon skin | 试试三文鱼皮做的 BC 卷 |
| `idea\|vancouver\|Pho at a Vietnamese noodle shop\|title` | Pho at a Vietnamese noodle shop | 越南粉店的越南河粉 |
| `idea\|vancouver\|Ramen at a noodle bar\|title` | Ramen at a noodle bar | 面馆的拉面 |
| `idea\|vancouver\|Ramen at a noodle bar\|note` | Best on a rainy day | 下雨天吃最合适 |
| `idea\|vancouver\|Fish and chips at Lonsdale Quay's market\|title` | Fish and chips at Lonsdale Quay's market | 朗斯代尔码头市场的炸鱼薯条 |
| `idea\|vancouver\|Food stalls in the Granville Island market\|title` | Food stalls in the Granville Island market | 格兰维尔岛市场的美食摊 |
| `idea\|vancouver\|Food stalls in the Granville Island market\|note` | Eat outside by the water | 坐到外面水边吃 |
| `idea\|vancouver\|Burgers and poutine in Whistler Village\|title` | Burgers and poutine in Whistler Village | 惠斯勒村的汉堡和肉汁奶酪薯条 |
| `idea\|vancouver\|Small plates and bistros on Main Street\|title` | Small plates and bistros on Main Street | 缅街的小盘菜和小酒馆 |
| `idea\|vancouver\|Small plates and bistros on Main Street\|note` | Mount Pleasant's busy strip | 快乐山最热闹的一段 |
| `idea\|vancouver\|Wild BC salmon at a seafood restaurant\|title` | Wild BC salmon at a seafood restaurant | 海鲜餐厅的 BC 省野生三文鱼 |
| `idea\|vancouver\|Wild BC salmon at a seafood restaurant\|note` | Ask for the wild catch | 点野生捕捞的 |
| `idea\|vancouver\|Small plates at a Japanese izakaya\|title` | Small plates at a Japanese izakaya | 日式居酒屋的小菜 |
| `idea\|vancouver\|Butter chicken and naan at a Punjabi restaurant\|title` | Butter chicken and naan at a Punjabi restaurant | 旁遮普餐厅的黄油鸡和馕 |
| `idea\|vancouver\|City lights from a Grouse Mountain restaurant\|title` | City lights from a Grouse Mountain restaurant | 在松鸡山餐厅俯瞰城市灯火 |
| `idea\|vancouver\|A Gastown gastropub on Water Street\|title` | A Gastown gastropub on Water Street | 煤气镇水街的美食酒吧 |
| `idea\|vancouver\|Spot prawns in season\|title` | Spot prawns in season | 当季斑点虾 |
| `idea\|vancouver\|Spot prawns in season\|note` | BC's short spring catch | BC 省春季短暂的捕捞期 |
| `idea\|reykjavik\|Hallgrímskirkja's tower views\|title` | Hallgrímskirkja's tower views | 哈尔格林姆斯教堂塔顶的风景 |
| `idea\|reykjavik\|Golden Circle day trip\|title` | Golden Circle day trip | 黄金圈一日游 |
| `idea\|reykjavik\|Golden Circle day trip\|note` | Þingvellir, Geysir and Gullfoss | 辛格维利尔、盖歇尔间歇泉和黄金瀑布 |
| `idea\|reykjavik\|South Coast day trip to Skógafoss and Reynisfjara\|title` | South Coast day trip to Skógafoss and Reynisfjara | 南岸一日游：斯科加瀑布和雷尼斯黑沙滩 |
| `idea\|reykjavik\|South Coast day trip to Skógafoss and Reynisfjara\|note` | Keep well back from the waves | 离海浪远一点 |
| `idea\|reykjavik\|Blue Lagoon soak\|title` | Blue Lagoon soak | 泡蓝湖温泉 |
| `idea\|reykjavik\|Blue Lagoon soak\|note` | Book a time ahead | 提前预约时段 |
| `idea\|reykjavik\|Harpa concert hall and the harbour\|title` | Harpa concert hall and the harbour | 哈帕音乐厅和港口 |
| `idea\|reykjavik\|Whale watching from the Old Harbour\|title` | Whale watching from the Old Harbour | 从老港出海观鲸 |
| `idea\|reykjavik\|Tjörnin pond and City Hall\|title` | Tjörnin pond and City Hall | 托宁湖和市政厅 |
| `idea\|reykjavik\|National Museum of Iceland\|title` | National Museum of Iceland | 冰岛国家博物馆 |
| `idea\|reykjavik\|The Settlement Exhibition's Viking-age longhouse\|title` | The Settlement Exhibition's Viking-age longhouse | 定居展览馆的维京时代长屋 |
| `idea\|reykjavik\|Sky Lagoon by the sea\|title` | Sky Lagoon by the sea | 海边的天空温泉 |
| `idea\|reykjavik\|Reykjanes Peninsula's lava fields\|title` | Reykjanes Peninsula's lava fields | 雷克雅内斯半岛的熔岩原 |
| `idea\|reykjavik\|Geothermal pool at dusk with locals\|title` | Geothermal pool at dusk with locals | 黄昏时和本地人一起泡地热泳池 |
| `idea\|reykjavik\|A concert at Harpa\|title` | A concert at Harpa | 在哈帕音乐厅听音乐会 |
| `idea\|reykjavik\|Northern lights tour\|title` | Northern lights tour | 北极光之旅 |
| `idea\|reykjavik\|Northern lights tour\|note` | September to April | 9 月至次年 4 月 |
| `idea\|reykjavik\|Midnight sun walk by the Sun Voyager\|title` | Midnight sun walk by the Sun Voyager | 太阳航海者雕塑旁的午夜阳光漫步 |
| `idea\|reykjavik\|Laugavegur's cafés and bars\|title` | Laugavegur's cafés and bars | 劳加维格街的咖啡馆和酒吧 |
| `idea\|reykjavik\|Skyr with berries at a café\|title` | Skyr with berries at a café | 咖啡馆的冰岛酸奶配莓果 |
| `idea\|reykjavik\|Skyr with berries at a café\|note` | Iceland's thick, tangy dairy | 冰岛特有的浓稠微酸乳品 |
| `idea\|reykjavik\|Kleinur and coffee at a bakery\|title` | Kleinur and coffee at a bakery | 面包店的冰岛麻花和咖啡 |
| `idea\|reykjavik\|Kleinur and coffee at a bakery\|note` | Twisted Icelandic doughnuts | 扭结形的冰岛油炸甜点 |
| `idea\|reykjavik\|Dark rye bread with smoked trout at a café\|title` | Dark rye bread with smoked trout at a café | 咖啡馆的黑麦面包配烟熏鳟鱼 |
| `idea\|reykjavik\|Snúður cinnamon rolls at a Downtown bakery\|title` | Snúður cinnamon rolls at a Downtown bakery | 市中心面包店的冰岛肉桂卷 |
| `idea\|reykjavik\|Snúður cinnamon rolls at a Downtown bakery\|note` | Iced and generous | 淋满糖霜，个头很大 |
| `idea\|reykjavik\|A hot dog from Bæjarins Beztu Pylsur\|note` | Order one with everything | 点一份全配料的 |
| `idea\|reykjavik\|Kjötsúpa, Icelandic lamb soup\|title` | Kjötsúpa, Icelandic lamb soup | 冰岛羊肉汤 |
| `idea\|reykjavik\|Kjötsúpa, Icelandic lamb soup\|note` | Hearty on a cold day | 冷天喝一碗很暖身 |
| `idea\|reykjavik\|Plokkfiskur, a fish and potato stew\|title` | Plokkfiskur, a fish and potato stew | 冰岛鱼肉土豆炖菜 |
| `idea\|reykjavik\|Plokkfiskur, a fish and potato stew\|note` | With buttered rye bread | 配抹黄油的黑麦面包 |
| `idea\|reykjavik\|Humarsúpa, a creamy langoustine soup\|title` | Humarsúpa, a creamy langoustine soup | 奶油海螯虾汤 |
| `idea\|reykjavik\|Fish and chips by the Old Harbour\|title` | Fish and chips by the Old Harbour | 老港边的炸鱼薯条 |
| `idea\|reykjavik\|Tomato soup in a Golden Circle greenhouse\|title` | Tomato soup in a Golden Circle greenhouse | 黄金圈温室里的番茄汤 |
| `idea\|reykjavik\|Fish of the day at an Old Harbour restaurant\|title` | Fish of the day at an Old Harbour restaurant | 老港餐厅的今日鲜鱼 |
| `idea\|reykjavik\|Fish of the day at an Old Harbour restaurant\|note` | Often Arctic char or cod | 常是北极红点鲑或鳕鱼 |
| `idea\|reykjavik\|Roast Icelandic lamb in a Downtown bistro\|title` | Roast Icelandic lamb in a Downtown bistro | 市中心小酒馆的烤冰岛羊肉 |
| `idea\|reykjavik\|Pan-fried Arctic char at a bistro\|title` | Pan-fried Arctic char at a bistro | 小酒馆的香煎北极红点鲑 |
| `idea\|reykjavik\|Cod with potatoes and browned butter\|title` | Cod with potatoes and browned butter | 鳕鱼配土豆和焦黄油 |
| `idea\|reykjavik\|A burger at a Reykjavík burger joint\|title` | A burger at a Reykjavík burger joint | 雷克雅未克汉堡店的汉堡 |
| `idea\|queenstown\|Sunrise over Lake Wakatipu\|title` | Sunrise over Lake Wakatipu | 瓦卡蒂普湖日出 |
| `idea\|queenstown\|Day trip to Milford Sound\|title` | Day trip to Milford Sound | 米尔福德峡湾一日游 |
| `idea\|queenstown\|Day trip to Glenorchy and Paradise\|title` | Day trip to Glenorchy and Paradise | 格林诺奇和天堂谷一日游 |
| `idea\|queenstown\|Day trip to Glenorchy and Paradise\|note` | A scenic 45-minute lake drive | 沿湖风景路，开车 45 分钟 |
| `idea\|queenstown\|Skyline Gondola and luge\|title` | Skyline Gondola and luge | 天空缆车和斜坡滑车 |
| `idea\|queenstown\|Bungy jump at Kawarau Bridge\|title` | Bungy jump at Kawarau Bridge | 卡瓦劳大桥蹦极 |
| `idea\|queenstown\|Shotover jet boat\|title` | Shotover jet boat | 沙特欧瓦河喷射快艇 |
| `idea\|queenstown\|Queenstown Gardens on the peninsula\|title` | Queenstown Gardens on the peninsula | 半岛上的皇后镇花园 |
| `idea\|queenstown\|Wine tasting in Gibbston Valley\|title` | Wine tasting in Gibbston Valley | 吉布斯顿山谷品酒 |
| `idea\|queenstown\|Arrowtown's gold-rush streets\|title` | Arrowtown's gold-rush streets | 箭镇的淘金热老街 |
| `idea\|queenstown\|Queenstown Hill walk\|title` | Queenstown Hill walk | 皇后镇山徒步 |
| `idea\|queenstown\|Skiing at Coronet Peak or The Remarkables\|title` | Skiing at Coronet Peak or The Remarkables | 在科罗内特峰或卓越山滑雪 |
| `idea\|queenstown\|Sunset from the Skyline deck\|title` | Sunset from the Skyline deck | 天空缆车观景台看日落 |
| `idea\|queenstown\|Stargazing beyond the town lights\|title` | Stargazing beyond the town lights | 到小镇灯光之外看星星 |
| `idea\|queenstown\|Queenstown's lakefront bars\|title` | Queenstown's lakefront bars | 皇后镇湖畔的酒吧 |
| `idea\|queenstown\|A flat white and a scone at a café\|title` | A flat white and a scone at a café | 咖啡馆的澳白和司康 |
| `idea\|queenstown\|Eggs Benedict with smoked salmon at a café\|title` | Eggs Benedict with smoked salmon at a café | 咖啡馆的烟熏三文鱼班尼迪克蛋 |
| `idea\|queenstown\|A mince and cheese pie from a bakery\|title` | A mince and cheese pie from a bakery | 面包店的芝士牛肉末派 |
| `idea\|queenstown\|A mince and cheese pie from a bakery\|note` | The Kiwi grab-and-go | 新西兰人的随手快食 |
| `idea\|queenstown\|Pies and coffee at an Arrowtown bakery\|title` | Pies and coffee at an Arrowtown bakery | 箭镇面包店的肉派和咖啡 |
| `idea\|queenstown\|A gourmet burger in town\|title` | A gourmet burger in town | 镇上的精品汉堡 |
| `idea\|queenstown\|A gourmet burger in town\|note` | The famous spot has a long queue | 那家名店总排长队 |
| `idea\|queenstown\|Fish and chips wrapped in paper\|title` | Fish and chips wrapped in paper | 纸包炸鱼薯条 |
| `idea\|queenstown\|Green-lipped mussels steamed in white wine\|title` | Green-lipped mussels steamed in white wine | 白葡萄酒蒸新西兰青口 |
| `idea\|queenstown\|Seafood chowder at a café\|title` | Seafood chowder at a café | 咖啡馆的海鲜浓汤 |
| `idea\|queenstown\|Cheese platters at a Gibbston Valley winery\|title` | Cheese platters at a Gibbston Valley winery | 吉布斯顿山谷酒庄的奶酪拼盘 |
| `idea\|queenstown\|Café plates on Arrowtown's Buckingham Street\|title` | Café plates on Arrowtown's Buckingham Street | 箭镇白金汉街的咖啡馆小食 |
| `idea\|queenstown\|Bluff oysters, a southern specialty\|title` | Bluff oysters, a southern specialty | 布拉夫生蚝，南岛特产 |
| `idea\|queenstown\|Bluff oysters, a southern specialty\|note` | In season from March | 3 月起当季 |
| `idea\|queenstown\|Lamb or venison at a lakefront restaurant\|title` | Lamb or venison at a lakefront restaurant | 湖畔餐厅的羊肉或鹿肉 |
| `idea\|queenstown\|Lamb rack with a Central Otago pinot noir\|title` | Lamb rack with a Central Otago pinot noir | 烤羊排配中奥塔哥黑皮诺 |
| `idea\|queenstown\|Blue cod and chips, a southern favorite\|title` | Blue cod and chips, a southern favorite | 蓝鳕鱼配薯条，南岛人的最爱 |
| `idea\|queenstown\|Pub classics by the fire at a local pub\|title` | Pub classics by the fire at a local pub | 本地酒吧炉火旁的经典酒吧菜 |
| `idea\|queenstown\|Bistro dishes in one of Arrowtown's old buildings\|title` | Bistro dishes in one of Arrowtown's old buildings | 箭镇老建筑里的小酒馆菜 |
| `idea\|cusco\|Plaza de Armas at first light\|title` | Plaza de Armas at first light | 晨光中的武器广场 |
| `idea\|cusco\|Rainbow Mountain trek\|title` | Rainbow Mountain trek | 彩虹山徒步 |
| `idea\|cusco\|Rainbow Mountain trek\|note` | Leaves around 4 a.m. | 凌晨 4 点左右出发 |
| `idea\|cusco\|Day trip to Machu Picchu\|title` | Day trip to Machu Picchu | 马丘比丘一日游 |
| `idea\|cusco\|Day trip to Machu Picchu\|note` | Book trains and tickets ahead | 提前订好火车票和门票 |
| `idea\|cusco\|Sacred Valley and Pisac market\|title` | Sacred Valley and Pisac market | 圣谷和皮萨克市集 |
| `idea\|cusco\|Qorikancha temple\|title` | Qorikancha temple | 科里坎查太阳神殿 |
| `idea\|cusco\|San Pedro Market\|title` | San Pedro Market | 圣佩德罗市场 |
| `idea\|cusco\|Museo de Arte Precolombino\|title` | Museo de Arte Precolombino | 前哥伦布时期艺术博物馆 |
| `idea\|cusco\|Sacsayhuamán's stone walls\|title` | Sacsayhuamán's stone walls | 萨克塞瓦曼的巨石墙 |
| `idea\|cusco\|San Blas' artisan streets\|title` | San Blas' artisan streets | 圣布拉斯的手工艺街巷 |
| `idea\|cusco\|Moray and the Maras salt pans\|title` | Moray and the Maras salt pans | 莫拉伊梯田和马拉斯盐田 |
| `idea\|cusco\|Cusco Cathedral\|title` | Cusco Cathedral | 库斯科大教堂 |
| `idea\|cusco\|Pisco sour at sunset over the plaza\|title` | Pisco sour at sunset over the plaza | 日落时俯瞰广场，喝杯皮斯科酸酒 |
| `idea\|cusco\|Stargazing above the Sacred Valley\|title` | Stargazing above the Sacred Valley | 在圣谷观星 |
| `idea\|cusco\|Mate de coca with bread and jam\|title` | Mate de coca with bread and jam | 古柯叶茶配面包和果酱 |
| `idea\|cusco\|Mate de coca with bread and jam\|note` | Cusco's morning tea | 库斯科人的早茶 |
| `idea\|cusco\|Tamales and api from a street vendor\|note` | Api is a warm purple corn drink | 阿皮是热乎的紫玉米饮品 |
| `idea\|cusco\|Quinoa porridge with fruit at a café\|title` | Quinoa porridge with fruit at a café | 咖啡馆的藜麦粥配水果 |
| `idea\|cusco\|Fresh juice at San Pedro Market's stalls\|title` | Fresh juice at San Pedro Market's stalls | 圣佩德罗市场摊位的鲜榨果汁 |
| `idea\|cusco\|Fresh juice at San Pedro Market's stalls\|note` | Order a jugo surtido, mixed fruit | 点一杯什锦果汁 |
| `idea\|cusco\|Lomo saltado at a local restaurant\|title` | Lomo saltado at a local restaurant | 本地餐馆的秘鲁炒牛柳 |
| `idea\|cusco\|Lomo saltado at a local restaurant\|note` | Stir-fried beef with fries and rice | 炒牛肉配薯条和米饭 |
| `idea\|cusco\|A menú at a neighborhood picantería\|title` | A menú at a neighborhood picantería | 街坊辣味小馆的套餐 |
| `idea\|cusco\|A menú at a neighborhood picantería\|note` | Soup, a main and chicha morada | 汤、主菜和紫玉米汁 |
| `idea\|cusco\|Roast cuy at a traditional quinta\|title` | Roast cuy at a traditional quinta | 传统庄园餐馆的烤豚鼠 |
| `idea\|cusco\|Roast cuy at a traditional quinta\|note` | Guinea pig, an Andean classic | 豚鼠，安第斯经典菜 |
| `idea\|cusco\|Soup and set plates at San Pedro Market's stalls\|title` | Soup and set plates at San Pedro Market's stalls | 圣佩德罗市场摊位的汤和套餐 |
| `idea\|cusco\|Trout from the Urubamba at a valley restaurant\|title` | Trout from the Urubamba at a valley restaurant | 山谷餐厅的乌鲁班巴河鳟鱼 |
| `idea\|cusco\|Peruvian dishes in Aguas Calientes\|title` | Peruvian dishes in Aguas Calientes | 热水镇的秘鲁菜 |
| `idea\|cusco\|Chiriuchu, the Corpus Christi feast dish\|note` | Served around the June festival | 6 月节庆前后供应 |
| `idea\|cusco\|Andean dishes with live music in a peña\|title` | Andean dishes with live music in a peña | 民谣酒馆里伴着现场音乐的安第斯菜 |
| `idea\|cusco\|Andean dishes with live music in a peña\|note` | Folk bands play as you eat | 边吃边听民谣乐队演奏 |
| `idea\|cusco\|Alpaca and quinoa at a Novoandino restaurant\|title` | Alpaca and quinoa at a Novoandino restaurant | 新安第斯风味餐厅的羊驼肉和藜麦 |
| `idea\|cusco\|Rocoto relleno, a stuffed spicy pepper\|title` | Rocoto relleno, a stuffed spicy pepper | 秘鲁酿辣椒 |
| `idea\|cusco\|Pollo a la brasa at a chicken joint\|title` | Pollo a la brasa at a chicken joint | 烤鸡店的秘鲁炭烤鸡 |
| `idea\|cusco\|Pollo a la brasa at a chicken joint\|note` | With fries and ají sauces | 配薯条和秘鲁辣酱 |
| `idea\|cusco\|Bistro dishes in a San Blas courtyard\|title` | Bistro dishes in a San Blas courtyard | 圣布拉斯庭院里的小酒馆菜 |
| `idea\|san-jose-costa-rica\|Birdwatching at dawn\|title` | Birdwatching at dawn | 黎明观鸟 |
| `idea\|san-jose-costa-rica\|Day trip to Poás Volcano\|title` | Day trip to Poás Volcano | 波阿斯火山一日游 |
| `idea\|san-jose-costa-rica\|Day trip to Poás Volcano\|note` | Book a park entry time ahead | 提前预约公园入园时段 |
| `idea\|san-jose-costa-rica\|White-water rafting on the Pacuare\|title` | White-water rafting on the Pacuare | 帕夸雷河激流漂流 |
| `idea\|san-jose-costa-rica\|White-water rafting on the Pacuare\|note` | A full day, with a riverside picnic | 全天行程，含河边野餐 |
| `idea\|san-jose-costa-rica\|La Paz Waterfall Gardens\|title` | La Paz Waterfall Gardens | 拉巴斯瀑布花园 |
| `idea\|san-jose-costa-rica\|National Museum and the Plaza de la Democracia\|title` | National Museum and the Plaza de la Democracia | 国家博物馆和民主广场 |
| `idea\|san-jose-costa-rica\|Coffee farm tour in the hills\|title` | Coffee farm tour in the hills | 山间咖啡农场之旅 |
| `idea\|san-jose-costa-rica\|Avenida Central's pedestrian street\|title` | Avenida Central's pedestrian street | 中央大道步行街 |
| `idea\|san-jose-costa-rica\|Gold Museum under the plaza\|title` | Gold Museum under the plaza | 广场地下的黄金博物馆 |
| `idea\|san-jose-costa-rica\|National Theatre\|title` | National Theatre | 国家剧院 |
| `idea\|san-jose-costa-rica\|Jade Museum's pre-Columbian collection\|title` | Jade Museum's pre-Columbian collection | 玉石博物馆的前哥伦布时期藏品 |
| `idea\|san-jose-costa-rica\|Costa Rican Art Museum in La Sabana park\|title` | Costa Rican Art Museum in La Sabana park | 拉萨瓦纳公园里的哥斯达黎加艺术博物馆 |
| `idea\|san-jose-costa-rica\|Sunset from the hills of Escazú\|title` | Sunset from the hills of Escazú | 在埃斯卡苏的山上看日落 |
| `idea\|san-jose-costa-rica\|Live music in Barrio Amón\|title` | Live music in Barrio Amón | 阿蒙区的现场音乐 |
| `idea\|san-jose-costa-rica\|Craft beer and cocktail bars in Barrio Escalante\|title` | Craft beer and cocktail bars in Barrio Escalante | 埃斯卡兰特区的精酿啤酒和鸡尾酒吧 |
| `idea\|san-jose-costa-rica\|Gallo pinto with eggs and natilla\|note` | Splash on some Salsa Lizano | 淋点利萨诺酱 |
| `idea\|san-jose-costa-rica\|Tortilla con queso at a soda\|title` | Tortilla con queso at a soda | 本地小馆的奶酪玉米饼 |
| `idea\|san-jose-costa-rica\|Fresh fruit and a batido at a soda\|title` | Fresh fruit and a batido at a soda | 小馆里的鲜果和果昔 |
| `idea\|san-jose-costa-rica\|Fresh fruit and a batido at a soda\|note` | Blended with milk or water | 加牛奶或水打成 |
| `idea\|san-jose-costa-rica\|Coffee in the National Theatre's café\|title` | Coffee in the National Theatre's café | 国家剧院咖啡馆的咖啡 |
| `idea\|san-jose-costa-rica\|Coffee in the National Theatre's café\|note` | Under the 1890s painted ceilings | 头顶是 1890 年代的彩绘天花板 |
| `idea\|san-jose-costa-rica\|A casado at the Central Market's sodas\|title` | A casado at the Central Market's sodas | 中央市场小馆的家常套饭 |
| `idea\|san-jose-costa-rica\|A casado at the Central Market's sodas\|note` | Rice, beans, salad and a meat | 米饭、豆子、沙拉和一份肉 |
| `idea\|san-jose-costa-rica\|Arroz con pollo at a soda\|title` | Arroz con pollo at a soda | 本地小馆的鸡肉饭 |
| `idea\|san-jose-costa-rica\|Olla de carne, a hearty beef and vegetable soup\|title` | Olla de carne, a hearty beef and vegetable soup | 牛肉蔬菜浓汤 |
| `idea\|san-jose-costa-rica\|Ceviche with soda crackers\|title` | Ceviche with soda crackers | 酸橘汁腌鱼配苏打饼干 |
| `idea\|san-jose-costa-rica\|Typical dishes at a Heredia coffee farm\|title` | Typical dishes at a Heredia coffee farm | 埃雷迪亚咖啡农场的特色菜 |
| `idea\|san-jose-costa-rica\|Fresh trout at a roadside restaurant near Poás\|title` | Fresh trout at a roadside restaurant near Poás | 波阿斯附近路边餐馆的鲜鳟鱼 |
| `idea\|san-jose-costa-rica\|A riverside picnic on the Pacuare rafting trip\|title` | A riverside picnic on the Pacuare rafting trip | 帕夸雷河漂流途中的河边野餐 |
| `idea\|san-jose-costa-rica\|Restaurants on Barrio Escalante's Calle 33\|title` | Restaurants on Barrio Escalante's Calle 33 | 埃斯卡兰特区 33 街的餐馆 |
| `idea\|san-jose-costa-rica\|Chifrijo and a cold Imperial at a bar\|note` | Rice, beans, chicharrón and pico | 米饭、豆子、炸猪皮和番茄莎莎 |
| `idea\|san-jose-costa-rica\|Sopa negra, black bean soup with an egg\|title` | Sopa negra, black bean soup with an egg | 卧个鸡蛋的黑豆汤 |
| `idea\|san-jose-costa-rica\|Whole fried fish with patacones\|title` | Whole fried fish with patacones | 整条炸鱼配炸青蕉片 |
| `idea\|san-jose-costa-rica\|Costa Rican classics in a Barrio Amón restaurant\|title` | Costa Rican classics in a Barrio Amón restaurant | 阿蒙区餐厅的哥斯达黎加经典菜 |
| `idea\|san-jose-costa-rica\|Grilled meats with valley views in the Escazú hills\|title` | Grilled meats with valley views in the Escazú hills | 埃斯卡苏山间看着山谷吃烤肉 |
| `idea\|nairobi\|Nairobi National Park game drive at dawn\|title` | Nairobi National Park game drive at dawn | 黎明时在内罗毕国家公园游猎 |
| `idea\|nairobi\|Giraffe Centre\|title` | Giraffe Centre | 长颈鹿中心 |
| `idea\|nairobi\|Masai Mara for the Great Migration\|title` | Masai Mara for the Great Migration | 去马赛马拉看动物大迁徙 |
| `idea\|nairobi\|Day trip to Lake Naivasha and Hell's Gate\|title` | Day trip to Lake Naivasha and Hell's Gate | 奈瓦沙湖和地狱之门一日游 |
| `idea\|nairobi\|Day trip to Lake Naivasha and Hell's Gate\|note` | Cycle past zebras in the gorge | 在峡谷里骑车，身边就是斑马 |
| `idea\|nairobi\|Sheldrick Elephant Orphanage\|title` | Sheldrick Elephant Orphanage | 谢尔德里克大象孤儿院 |
| `idea\|nairobi\|Sheldrick Elephant Orphanage\|note` | Book the 11 a.m. visit ahead | 提前预约上午 11 点的参观 |
| `idea\|nairobi\|Karen Blixen Museum\|title` | Karen Blixen Museum | 凯伦·布里克森博物馆 |
| `idea\|nairobi\|Nairobi National Museum\|title` | Nairobi National Museum | 内罗毕国家博物馆 |
| `idea\|nairobi\|The view from KICC's rooftop helipad\|title` | The view from KICC's rooftop helipad | 肯雅塔国际会议中心楼顶停机坪的风景 |
| `idea\|nairobi\|Kazuri bead workshop\|title` | Kazuri bead workshop | 卡祖里串珠工坊 |
| `idea\|nairobi\|Maasai Market\|title` | Maasai Market | 马赛市集 |
| `idea\|nairobi\|Ngong Hills walk\|title` | Ngong Hills walk | 恩贡山徒步 |
| `idea\|nairobi\|Ngong Hills walk\|note` | Go with a ranger or a guide | 请护林员或向导同行 |
| `idea\|nairobi\|Karura Forest's waterfall trail\|title` | Karura Forest's waterfall trail | 卡鲁拉森林的瀑布步道 |
| `idea\|nairobi\|Traditional dances at the Bomas of Kenya\|title` | Traditional dances at the Bomas of Kenya | 博马斯民俗村的传统舞蹈 |
| `idea\|nairobi\|Sunset from a rooftop in Westlands\|title` | Sunset from a rooftop in Westlands | 在韦斯特兰兹的屋顶看日落 |
| `idea\|nairobi\|Live music in Westlands\|title` | Live music in Westlands | 韦斯特兰兹的现场音乐 |
| `idea\|nairobi\|Mandazi and chai at a local café\|note` | Sweet fried dough with spiced tea | 甜炸面团配香料茶 |
| `idea\|nairobi\|Chapati with beans or eggs\|title` | Chapati with beans or eggs | 恰巴提薄饼配豆子或鸡蛋 |
| `idea\|nairobi\|Uji, a warm millet porridge\|title` | Uji, a warm millet porridge | 热乎的小米粥 |
| `idea\|nairobi\|Kenyan coffee at a Westlands café\|title` | Kenyan coffee at a Westlands café | 韦斯特兰兹咖啡馆的肯尼亚咖啡 |
| `idea\|nairobi\|Kenyan coffee at a Westlands café\|note` | Grown in the nearby highlands | 产自附近的高地 |
| `idea\|nairobi\|Nyama choma, grilled goat, at a local joint\|title` | Nyama choma, grilled goat, at a local joint | 本地小馆的炭烤羊肉 |
| `idea\|nairobi\|Nyama choma, grilled goat, at a local joint\|note` | With kachumbari and ugali | 配番茄洋葱沙拉和玉米糊 |
| `idea\|nairobi\|Pilau, spiced rice, with beef stew\|title` | Pilau, spiced rice, with beef stew | 香料抓饭配炖牛肉 |
| `idea\|nairobi\|Fried tilapia with ugali and greens\|title` | Fried tilapia with ugali and greens | 炸罗非鱼配玉米糊和青菜 |
| `idea\|nairobi\|Plates at a garden restaurant in leafy Langata\|title` | Plates at a garden restaurant in leafy Langata | 绿树成荫的兰加塔花园餐厅 |
| `idea\|nairobi\|A café in the gardens by the Karen Blixen Museum\|title` | A café in the gardens by the Karen Blixen Museum | 凯伦·布里克森博物馆旁花园里的咖啡馆 |
| `idea\|nairobi\|Grilled fish by Lake Naivasha\|title` | Grilled fish by Lake Naivasha | 奈瓦沙湖畔的烤鱼 |
| `idea\|nairobi\|A bush picnic on a Mara game drive\|title` | A bush picnic on a Mara game drive | 马赛马拉游猎途中的丛林野餐 |
| `idea\|nairobi\|Kenyan classics: ugali, sukuma wiki and stew\|title` | Kenyan classics: ugali, sukuma wiki and stew | 肯尼亚经典：玉米糊、炒羽衣甘蓝和炖菜 |
| `idea\|nairobi\|A meat feast at Carnivore on Langata Road\|title` | A meat feast at Carnivore on Langata Road | 兰加塔路食肉动物餐厅的烤肉盛宴 |
| `idea\|nairobi\|A meat feast at Carnivore on Langata Road\|note` | Grilled on Maasai swords | 用马赛长剑串着烤 |
| `idea\|nairobi\|Swahili coconut fish curry with pilau\|title` | Swahili coconut fish curry with pilau | 斯瓦希里椰汁咖喱鱼配抓饭 |
| `idea\|nairobi\|Kienyeji chicken, slow-cooked free-range\|title` | Kienyeji chicken, slow-cooked free-range | 慢炖肯尼亚土鸡 |
| `idea\|nairobi\|Indian curries in Westlands and Parklands\|title` | Indian curries in Westlands and Parklands | 韦斯特兰兹和帕克兰兹的印度咖喱 |
| `idea\|cape-town\|Lion's Head sunrise hike\|title` | Lion's Head sunrise hike | 狮头山日出徒步 |
| `idea\|cape-town\|Table Mountain cable car\|title` | Table Mountain cable car | 桌山缆车 |
| `idea\|cape-town\|Table Mountain cable car\|note` | It closes in high winds | 大风天会停运 |
| `idea\|cape-town\|Boulders Beach penguins\|title` | Boulders Beach penguins | 博尔德斯海滩的企鹅 |
| `idea\|cape-town\|Whale watching in Hermanus\|title` | Whale watching in Hermanus | 赫曼努斯观鲸 |
| `idea\|cape-town\|Whale watching in Hermanus\|note` | June to November | 6 月至 11 月 |
| `idea\|cape-town\|Cape Point and the Cape of Good Hope\|title` | Cape Point and the Cape of Good Hope | 开普角和好望角 |
| `idea\|cape-town\|Cape Point and the Cape of Good Hope\|note` | Drive back over Chapman's Peak | 回程走查普曼峰公路 |
| `idea\|cape-town\|Robben Island ferry\|title` | Robben Island ferry | 乘渡轮去罗本岛 |
| `idea\|cape-town\|Robben Island ferry\|note` | Book ahead; wind cancels some sailings | 提前预订；大风时部分班次取消 |
| `idea\|cape-town\|District Six Museum\|title` | District Six Museum | 第六区博物馆 |
| `idea\|cape-town\|The Company's Garden and its museums\|title` | The Company's Garden and its museums | 公司花园及周边博物馆 |
| `idea\|cape-town\|Kirstenbosch Gardens\|title` | Kirstenbosch Gardens | 克斯滕博斯植物园 |
| `idea\|cape-town\|Bo-Kaap's colourful streets\|title` | Bo-Kaap's colourful streets | 波卡普的彩色街道 |
| `idea\|cape-town\|Wine tasting in Stellenbosch\|title` | Wine tasting in Stellenbosch | 斯泰伦博斯品酒 |
| `idea\|cape-town\|Zeitz MOCAA in the old grain silo\|title` | Zeitz MOCAA in the old grain silo | 老谷仓里的蔡茨非洲当代艺术博物馆 |
| `idea\|cape-town\|Sunset at Camps Bay\|title` | Sunset at Camps Bay | 坎普斯湾看日落 |
| `idea\|cape-town\|Sunset picnic on Signal Hill\|title` | Sunset picnic on Signal Hill | 信号山日落野餐 |
| `idea\|cape-town\|Long Street's bars\|title` | Long Street's bars | 长街的酒吧 |
| `idea\|cape-town\|Rusks dunked in rooibos tea\|title` | Rusks dunked in rooibos tea | 南非脆饼干蘸国宝茶 |
| `idea\|cape-town\|Eggs with boerewors sausage at a café\|title` | Eggs with boerewors sausage at a café | 咖啡馆的鸡蛋配南非农夫香肠 |
| `idea\|cape-town\|Mielie pap, maize porridge, with butter\|title` | Mielie pap, maize porridge, with butter | 黄油玉米粥 |
| `idea\|cape-town\|Cape Malay koesisters in Bo-Kaap\|title` | Cape Malay koesisters in Bo-Kaap | 波卡普的开普马来甜甜圈 |
| `idea\|cape-town\|Cape Malay koesisters in Bo-Kaap\|note` | Spiced, coconut-dusted doughnuts | 香料甜甜圈，撒满椰丝 |
| `idea\|cape-town\|Fish and chips at the V&A Waterfront\|title` | Fish and chips at the V&A Waterfront | V&A 海滨区的炸鱼薯条 |
| `idea\|cape-town\|Fish and chips at the V&A Waterfront\|note` | Watch the seals by the harbour | 看看港口边的海豹 |
| `idea\|cape-town\|A Gatsby, Cape Town's giant sandwich\|title` | A Gatsby, Cape Town's giant sandwich | 盖茨比，开普敦的超大三明治 |
| `idea\|cape-town\|A Gatsby, Cape Town's giant sandwich\|note` | Big enough to share | 够几个人分着吃 |
| `idea\|cape-town\|A boerewors roll from a braai stand\|title` | A boerewors roll from a braai stand | 烧烤摊的农夫香肠卷 |
| `idea\|cape-town\|Samoosas and curry at a Cape Malay takeaway\|title` | Samoosas and curry at a Cape Malay takeaway | 开普马来外卖店的萨摩萨和咖喱 |
| `idea\|cape-town\|Bobotie at a Cape Malay restaurant in Bo-Kaap\|note` | Spiced mince under an egg custard | 香料肉末上覆一层蛋奶 |
| `idea\|cape-town\|Fish and chips by Simon's Town harbour\|title` | Fish and chips by Simon's Town harbour | 西蒙镇港口边的炸鱼薯条 |
| `idea\|cape-town\|Platters at a Stellenbosch wine estate\|title` | Platters at a Stellenbosch wine estate | 斯泰伦博斯酒庄的拼盘 |
| `idea\|cape-town\|Seafood with harbour views at the Waterfront\|title` | Seafood with harbour views at the Waterfront | V&A 海滨区看着港景吃海鲜 |
| `idea\|cape-town\|Braaied lamb chops and boerewors\|title` | Braaied lamb chops and boerewors | 南非烧烤羊排和农夫香肠 |
| `idea\|cape-town\|Grilled line fish of the day\|title` | Grilled line fish of the day | 当天钓获的烤鱼 |
| `idea\|cape-town\|Springbok or ostrich steak at a grill\|title` | Springbok or ostrich steak at a grill | 烤肉馆的跳羚排或鸵鸟排 |
| `idea\|cape-town\|Small plates on Bree Street\|title` | Small plates on Bree Street | 布里街的小盘菜 |
| `idea\|cape-town\|Seafood on Camps Bay's restaurant strip\|title` | Seafood on Camps Bay's restaurant strip | 坎普斯湾餐厅街的海鲜 |
| `idea\|cape-town\|Seafood on Camps Bay's restaurant strip\|note` | Book a table for sunset | 订个能看日落的位子 |
| `idea\|banff\|Lake Louise at sunrise\|title` | Lake Louise at sunrise | 日出时的路易斯湖 |
| `idea\|banff\|Moraine Lake by shuttle\|title` | Moraine Lake by shuttle | 乘接驳车去梦莲湖 |
| `idea\|banff\|Moraine Lake by shuttle\|note` | No private cars; book the shuttle | 私家车禁入，请预约接驳车 |
| `idea\|banff\|Banff Gondola up Sulphur Mountain\|title` | Banff Gondola up Sulphur Mountain | 乘班夫缆车上硫磺山 |
| `idea\|banff\|Tunnel Mountain summit hike\|title` | Tunnel Mountain summit hike | 隧道山登顶徒步 |
| `idea\|banff\|Tunnel Mountain summit hike\|note` | A short climb from town | 从镇上出发，爬一小段就到 |
| `idea\|banff\|Day trip to Yoho's Emerald Lake\|title` | Day trip to Yoho's Emerald Lake | 幽鹤翡翠湖一日游 |
| `idea\|banff\|Day trip to Yoho's Emerald Lake\|note` | Just over the BC border | 刚过 BC 省界 |
| `idea\|banff\|Johnston Canyon's falls\|title` | Johnston Canyon's falls | 约翰斯顿峡谷的瀑布 |
| `idea\|banff\|Icefields Parkway drive\|title` | Icefields Parkway drive | 冰原大道自驾 |
| `idea\|banff\|Icefields Parkway drive\|note` | Few services on the way; fill up first | 沿途补给少，先加满油 |
| `idea\|banff\|Skiing at Sunshine Village or Lake Louise\|title` | Skiing at Sunshine Village or Lake Louise | 在阳光村或路易斯湖滑雪 |
| `idea\|banff\|Banff Upper Hot Springs\|title` | Banff Upper Hot Springs | 班夫上温泉 |
| `idea\|banff\|Cave and Basin National Historic Site\|title` | Cave and Basin National Historic Site | 洞穴与盆地国家历史遗址 |
| `idea\|banff\|Bow Falls and the Hoodoos trail\|title` | Bow Falls and the Hoodoos trail | 弓河瀑布和石林步道 |
| `idea\|banff\|Whyte Museum of the Canadian Rockies\|title` | Whyte Museum of the Canadian Rockies | 怀特加拿大落基山博物馆 |
| `idea\|banff\|Canoe on Lake Louise\|title` | Canoe on Lake Louise | 在路易斯湖划独木舟 |
| `idea\|banff\|Sunset at Vermilion Lakes\|title` | Sunset at Vermilion Lakes | 朱砂湖看日落 |
| `idea\|banff\|Stargazing over the Rockies\|title` | Stargazing over the Rockies | 在落基山脉观星 |
| `idea\|banff\|Pancakes with maple syrup at a diner\|title` | Pancakes with maple syrup at a diner | 美式小馆的枫糖浆松饼 |
| `idea\|banff\|Eggs Benedict at a mountain café\|title` | Eggs Benedict at a mountain café | 山间咖啡馆的班尼迪克蛋 |
| `idea\|banff\|Coffee and a cinnamon bun at a bakery\|title` | Coffee and a cinnamon bun at a bakery | 面包店的咖啡和肉桂卷 |
| `idea\|banff\|Pastries and coffee in Lake Louise village\|title` | Pastries and coffee in Lake Louise village | 路易斯湖村的糕点和咖啡 |
| `idea\|banff\|Bison burgers on Banff Avenue\|title` | Bison burgers on Banff Avenue | 班夫大道上的野牛汉堡 |
| `idea\|banff\|Poutine, fries with gravy and cheese curds\|title` | Poutine, fries with gravy and cheese curds | 肉汁奶酪薯条 |
| `idea\|banff\|Soup and a sandwich at a mountain café\|title` | Soup and a sandwich at a mountain café | 山间咖啡馆的汤和三明治 |
| `idea\|banff\|An Alberta beef dip sandwich at a pub\|title` | An Alberta beef dip sandwich at a pub | 酒吧的阿尔伯塔牛肉蘸汁三明治 |
| `idea\|banff\|Pub fare in Lake Louise village\|title` | Pub fare in Lake Louise village | 路易斯湖村的酒吧菜 |
| `idea\|banff\|Tea and soup at the Lake Agnes Tea House\|title` | Tea and soup at the Lake Agnes Tea House | 阿格尼斯湖茶屋的茶和汤 |
| `idea\|banff\|Tea and soup at the Lake Agnes Tea House\|note` | A 3.5 km hike up from the lake | 从湖边徒步上山 3.5 公里 |
| `idea\|banff\|A bistro in Field, Yoho's village\|title` | A bistro in Field, Yoho's village | 幽鹤菲尔德村的小酒馆 |
| `idea\|banff\|Alberta beef at a Banff Avenue steakhouse\|title` | Alberta beef at a Banff Avenue steakhouse | 班夫大道牛排馆的阿尔伯塔牛肉 |
| `idea\|banff\|Fondue at a chalet-style Banff restaurant\|title` | Fondue at a chalet-style Banff restaurant | 班夫木屋风餐厅的奶酪火锅 |
| `idea\|banff\|Elk, bison and venison at a game restaurant\|title` | Elk, bison and venison at a game restaurant | 野味餐厅的马鹿、野牛和鹿肉 |
| `idea\|banff\|Pizza and a pint at a brewpub\|title` | Pizza and a pint at a brewpub | 自酿啤酒馆的比萨和啤酒 |
| `idea\|banff\|Stews and pot pies at a mountain lodge\|title` | Stews and pot pies at a mountain lodge | 山间旅舍的炖菜和酥皮肉派 |
| `idea\|banff\|Lake views from a Château Lake Louise restaurant\|title` | Lake views from a Château Lake Louise restaurant | 路易斯湖城堡酒店餐厅的湖景 |
| `idea\|banff\|Lake views from a Château Lake Louise restaurant\|note` | Book ahead | 建议提前预订 |
| `idea\|salt-lake-city\|Temple Square\|title` | Temple Square | 圣殿广场 |
| `idea\|salt-lake-city\|Natural History Museum of Utah\|title` | Natural History Museum of Utah | 犹他自然历史博物馆 |
| `idea\|salt-lake-city\|Skiing at Alta or Snowbird\|title` | Skiing at Alta or Snowbird | 去阿尔塔或雪鸟滑雪 |
| `idea\|salt-lake-city\|Skiing at Alta or Snowbird\|note` | About 40 minutes up the canyon | 沿峡谷上山约 40 分钟 |
| `idea\|salt-lake-city\|Antelope Island's bison and salt flats\|title` | Antelope Island's bison and salt flats | 羚羊岛的野牛和盐滩 |
| `idea\|salt-lake-city\|Brigham Young's Beehive House\|title` | Brigham Young's Beehive House | 杨百翰的蜂巢屋 |
| `idea\|salt-lake-city\|Brigham Young's Beehive House\|note` | Free guided tours | 有免费导览 |
| `idea\|salt-lake-city\|Utah State Capitol\|title` | Utah State Capitol | 犹他州议会大厦 |
| `idea\|salt-lake-city\|Park City's Main Street\|title` | Park City's Main Street | 帕克城主街 |
| `idea\|salt-lake-city\|Sugar House Park and Highland Drive\|title` | Sugar House Park and Highland Drive | 糖屋公园和高地大道 |
| `idea\|salt-lake-city\|Hiking in Big Cottonwood Canyon\|title` | Hiking in Big Cottonwood Canyon | 大棉木峡谷徒步 |
| `idea\|salt-lake-city\|Sunset from the Capitol steps\|title` | Sunset from the Capitol steps | 在议会大厦台阶上看日落 |
| `idea\|salt-lake-city\|A Utah Jazz game or a show\|title` | A Utah Jazz game or a show | 看犹他爵士队比赛或演出 |
| `idea\|salt-lake-city\|Utah scones with honey butter\|title` | Utah scones with honey butter | 犹他司康配蜂蜜黄油 |
| `idea\|salt-lake-city\|Utah scones with honey butter\|note` | Fried dough, not a British scone | 其实是炸面饼，不是英式司康 |
| `idea\|salt-lake-city\|Huevos rancheros at a Mexican café\|title` | Huevos rancheros at a Mexican café | 墨西哥咖啡馆的牧场煎蛋 |
| `idea\|salt-lake-city\|Pastries and coffee at a downtown bakery\|title` | Pastries and coffee at a downtown bakery | 市中心面包房的糕点和咖啡 |
| `idea\|salt-lake-city\|A pastrami burger with fry sauce\|title` | A pastrami burger with fry sauce | 熏牛肉汉堡配薯条酱 |
| `idea\|salt-lake-city\|A pastrami burger with fry sauce\|note` | Utah's pink dipping sauce | 犹他特色的粉色蘸酱 |
| `idea\|salt-lake-city\|Kalua pork and rice at a Hawaiian grill\|note` | Utah has a big Polynesian community | 犹他有很大的波利尼西亚社区 |
| `idea\|salt-lake-city\|Pho at a Vietnamese noodle house\|title` | Pho at a Vietnamese noodle house | 越南粉店的河粉 |
| `idea\|salt-lake-city\|Sandwiches and soup at a Sugar House café\|title` | Sandwiches and soup at a Sugar House café | 糖屋区咖啡馆的三明治和汤 |
| `idea\|salt-lake-city\|Bison burgers at a Main Street saloon\|title` | Bison burgers at a Main Street saloon | 主街老酒馆的野牛肉汉堡 |
| `idea\|salt-lake-city\|A picnic on Antelope Island's shore\|title` | A picnic on Antelope Island's shore | 在羚羊岛湖岸野餐 |
| `idea\|salt-lake-city\|A picnic on Antelope Island's shore\|note` | Bring food from town | 从城里带上吃的 |
| `idea\|salt-lake-city\|Mole at Red Iguana\|note` | Known for its moles; expect a line | 以莫莱酱出名，常要排队 |
| `idea\|salt-lake-city\|Pub food and a local ale at a brewpub\|title` | Pub food and a local ale at a brewpub | 精酿酒馆的简餐和本地艾尔啤酒 |
| `idea\|salt-lake-city\|Ramen at a neighborhood noodle bar\|title` | Ramen at a neighborhood noodle bar | 街坊面馆的拉面 |
| `idea\|salt-lake-city\|Elk or bison at a Main Street restaurant\|title` | Elk or bison at a Main Street restaurant | 主街餐厅的鹿肉或野牛肉 |
| `idea\|zurich\|Lake Zurich's promenade at sunrise\|title` | Lake Zurich's promenade at sunrise | 日出时的苏黎世湖滨步道 |
| `idea\|zurich\|Old Town and the Grossmünster\|title` | Old Town and the Grossmünster | 老城和苏黎世大教堂 |
| `idea\|zurich\|Swiss National Museum\|title` | Swiss National Museum | 瑞士国家博物馆 |
| `idea\|zurich\|Day trip to Lucerne\|title` | Day trip to Lucerne | 卢塞恩一日游 |
| `idea\|zurich\|Day trip to Lucerne\|note` | Trains take under an hour | 坐火车不到一小时 |
| `idea\|zurich\|Ski day trip to the Flumserberg\|title` | Ski day trip to the Flumserberg | 弗卢姆瑟山滑雪一日游 |
| `idea\|zurich\|Ski day trip to the Flumserberg\|note` | About an hour by train and gondola | 坐火车再换缆车，约一小时 |
| `idea\|zurich\|Uetliberg hike above the city\|title` | Uetliberg hike above the city | 于特利山徒步，俯瞰全城 |
| `idea\|zurich\|Kunsthaus Zürich\|title` | Kunsthaus Zürich | 苏黎世美术馆 |
| `idea\|zurich\|Fraumünster's Chagall windows\|title` | Fraumünster's Chagall windows | 圣母大教堂的夏加尔彩窗 |
| `idea\|zurich\|Bahnhofstrasse and Paradeplatz\|title` | Bahnhofstrasse and Paradeplatz | 班霍夫大街和阅兵广场 |
| `idea\|zurich\|Lake boat cruise\|title` | Lake boat cruise | 苏黎世湖游船 |
| `idea\|zurich\|Lindt Home of Chocolate\|title` | Lindt Home of Chocolate | 瑞士莲巧克力之家 |
| `idea\|zurich\|Sunset at the Lindenhof\|title` | Sunset at the Lindenhof | 在林登霍夫看日落 |
| `idea\|zurich\|Christmas markets in the old town\|title` | Christmas markets in the old town | 老城的圣诞市集 |
| `idea\|zurich\|Bars in Zurich West\|title` | Bars in Zurich West | 苏黎世西区的酒吧 |
| `idea\|zurich\|Gipfeli and a café crème at a bakery\|note` | The Swiss croissant | 瑞士版的牛角包 |
| `idea\|zurich\|Birchermüesli at a café\|note` | Invented in Zurich around 1900 | 约 1900 年发明于苏黎世 |
| `idea\|zurich\|Zopf bread with butter and jam\|title` | Zopf bread with butter and jam | 辫子面包配黄油和果酱 |
| `idea\|zurich\|Zopf bread with butter and jam\|note` | A braided Sunday loaf | 瑞士人周日吃的编结面包 |
| `idea\|zurich\|Rösti or fondue in an Old Town tavern\|title` | Rösti or fondue in an Old Town tavern | 老城酒馆的瑞士薯饼或芝士火锅 |
| `idea\|zurich\|A veal bratwurst from a sausage stand\|title` | A veal bratwurst from a sausage stand | 香肠摊的小牛肉烤肠 |
| `idea\|zurich\|A veal bratwurst from a sausage stand\|note` | With a Bürli roll and mustard | 配小圆面包和芥末 |
| `idea\|zurich\|Älplermagronen with applesauce\|title` | Älplermagronen with applesauce | 阿尔卑斯牧人通心粉配苹果酱 |
| `idea\|zurich\|Älplermagronen with applesauce\|note` | Alpine pasta with potato and cheese | 加土豆和奶酪的高山意面 |
| `idea\|zurich\|Wurstsalat with cheese at a Beiz\|title` | Wurstsalat with cheese at a Beiz | 小酒馆的香肠沙拉配奶酪 |
| `idea\|zurich\|The vegetarian buffet at Hiltl, since 1898\|note` | Pay by weight | 按重量计价 |
| `idea\|zurich\|Lucerne's Chügelipastete, a puff-pastry pie\|note` | Veal and mushrooms in cream | 内馅是奶油小牛肉和蘑菇 |
| `idea\|zurich\|Zürcher Geschnetzeltes and rösti in the Niederdorf\|title` | Zürcher Geschnetzeltes and rösti in the Niederdorf | 尼德多夫的苏黎世小牛肉配薯饼 |
| `idea\|zurich\|Zürcher Geschnetzeltes and rösti in the Niederdorf\|note` | Veal strips in a cream sauce | 奶油酱汁烩小牛肉条 |
| `idea\|zurich\|Cheese fondue at a Swiss restaurant\|title` | Cheese fondue at a Swiss restaurant | 瑞士餐厅的芝士火锅 |
| `idea\|zurich\|Cheese fondue at a Swiss restaurant\|note` | The crust at the bottom is a treat | 锅底焦脆的芝士最香 |
| `idea\|zurich\|Raclette with potatoes and pickles\|title` | Raclette with potatoes and pickles | 拉克莱特烤芝士配土豆和酸黄瓜 |
| `idea\|zurich\|Lake perch fillets with tartar sauce\|title` | Lake perch fillets with tartar sauce | 湖鲈鱼柳配塔塔酱 |
| `idea\|zurich\|Swiss classics at Kronenhalle, among Chagalls\|note` | Book ahead | 建议提前预订 |
| `idea\|sapporo\|Odori Park at sunrise\|title` | Odori Park at sunrise | 日出时的大通公园 |
| `idea\|sapporo\|Hokkaido Shrine in Maruyama Park\|title` | Hokkaido Shrine in Maruyama Park | 圆山公园里的北海道神宫 |
| `idea\|sapporo\|Sapporo Clock Tower\|title` | Sapporo Clock Tower | 札幌钟楼 |
| `idea\|sapporo\|Day trip to Otaru's canal and glassworks\|title` | Day trip to Otaru's canal and glassworks | 小樽运河和玻璃工坊一日游 |
| `idea\|sapporo\|Day trip to Otaru's canal and glassworks\|note` | About 40 minutes by train | 坐火车约 40 分钟 |
| `idea\|sapporo\|Lavender fields in Furano\|title` | Lavender fields in Furano | 富良野的薰衣草花田 |
| `idea\|sapporo\|Lavender fields in Furano\|note` | About two hours each way | 单程约两小时 |
| `idea\|sapporo\|Sapporo Beer Museum\|title` | Sapporo Beer Museum | 札幌啤酒博物馆 |
| `idea\|sapporo\|Historical Village of Hokkaido\|title` | Historical Village of Hokkaido | 北海道开拓村 |
| `idea\|sapporo\|Tanukikoji's covered shopping street\|title` | Tanukikoji's covered shopping street | 狸小路的拱廊商店街 |
| `idea\|sapporo\|Moerenuma Park\|title` | Moerenuma Park | 莫埃来沼公园 |
| `idea\|sapporo\|Shiroi Koibito Park\|title` | Shiroi Koibito Park | 白色恋人公园 |
| `idea\|sapporo\|Sapporo TV Tower and an Odori Park walk\|title` | Sapporo TV Tower and an Odori Park walk | 札幌电视塔和大通公园漫步 |
| `idea\|sapporo\|Skiing at Sapporo Teine\|title` | Skiing at Sapporo Teine | 去札幌手稻滑雪 |
| `idea\|sapporo\|Skiing at Sapporo Teine\|note` | About 40 minutes from downtown | 距市中心约 40 分钟 |
| `idea\|sapporo\|Sapporo Snow Festival\|title` | Sapporo Snow Festival | 札幌冰雪节 |
| `idea\|sapporo\|Mount Moiwa ropeway at sunset\|title` | Mount Moiwa ropeway at sunset | 日落时乘藻岩山缆车 |
| `idea\|sapporo\|Susukino's nightlife\|title` | Susukino's nightlife | 薄野的夜生活 |
| `idea\|sapporo\|Kaisendon at Nijo Market\|title` | Kaisendon at Nijo Market | 二条市场的海鲜盖饭 |
| `idea\|sapporo\|Kaisendon at Nijo Market\|note` | A bowl of rice topped with seafood | 米饭上铺满海鲜 |
| `idea\|sapporo\|Melonpan and Hokkaido milk at a bakery\|title` | Melonpan and Hokkaido milk at a bakery | 面包店的蜜瓜包和北海道牛奶 |
| `idea\|sapporo\|A morning set at a kissaten\|note` | Toast, an egg and coffee | 吐司、鸡蛋和咖啡 |
| `idea\|sapporo\|Onigiri and hot tea from a konbini\|title` | Onigiri and hot tea from a konbini | 便利店的饭团和热茶 |
| `idea\|sapporo\|Onigiri and hot tea from a konbini\|note` | Try salmon or ikura | 试试三文鱼或鲑鱼子 |
| `idea\|sapporo\|Soup curry at a Sapporo curry house\|title` | Soup curry at a Sapporo curry house | 札幌咖喱店的汤咖喱 |
| `idea\|sapporo\|Soup curry at a Sapporo curry house\|note` | Pick your spice level | 可以自选辣度 |
| `idea\|sapporo\|Conveyor-belt sushi with Hokkaido seafood\|title` | Conveyor-belt sushi with Hokkaido seafood | 北海道海鲜回转寿司 |
| `idea\|sapporo\|A bento from Odori's department-store food halls\|title` | A bento from Odori's department-store food halls | 大通百货地下美食街的便当 |
| `idea\|sapporo\|Sushi on Otaru's Sushi-ya Dori\|title` | Sushi on Otaru's Sushi-ya Dori | 小樽寿司屋通的寿司 |
| `idea\|sapporo\|Omu curry, Furano's omelet curry\|title` | Omu curry, Furano's omelet curry | 富良野蛋包咖喱饭 |
| `idea\|sapporo\|Omu curry, Furano's omelet curry\|note` | Served with a bottle of local milk | 配一瓶当地牛奶 |
| `idea\|sapporo\|Miso ramen in Susukino's Ramen Alley\|title` | Miso ramen in Susukino's Ramen Alley | 薄野拉面横丁的味噌拉面 |
| `idea\|sapporo\|Miso ramen in Susukino's Ramen Alley\|note` | Order it with butter and corn | 加黄油和玉米 |
| `idea\|sapporo\|Jingisukan at the Sapporo Beer Garden\|title` | Jingisukan at the Sapporo Beer Garden | 札幌啤酒园的成吉思汗烤肉 |
| `idea\|sapporo\|Jingisukan at the Sapporo Beer Garden\|note` | Lamb grilled on a dome-shaped pan | 在圆顶铁锅上烤羊肉 |
| `idea\|sapporo\|Hairy crab and king crab at a Susukino crab house\|title` | Hairy crab and king crab at a Susukino crab house | 薄野螃蟹馆的毛蟹和帝王蟹 |
| `idea\|sapporo\|Seafood and sake at a Tanukikoji izakaya\|title` | Seafood and sake at a Tanukikoji izakaya | 狸小路居酒屋的海鲜和清酒 |
| `idea\|sapporo\|Small plates and Sapporo Classic at an izakaya\|title` | Small plates and Sapporo Classic at an izakaya | 居酒屋的小菜和札幌经典啤酒 |
| `idea\|sapporo\|Small plates and Sapporo Classic at an izakaya\|note` | A beer sold only in Hokkaido | 只在北海道卖的啤酒 |
| `idea\|sapporo\|Robatayaki: seafood grilled at the counter\|title` | Robatayaki: seafood grilled at the counter | 炉端烧：吧台前现烤海鲜 |
| `idea\|sapporo\|Jingisukan at a smoky lamb grill\|title` | Jingisukan at a smoky lamb grill | 烟火缭绕的烤羊馆里的成吉思汗烤肉 |
| `idea\|lake-tahoe\|Sunrise at Emerald Bay\|title` | Sunrise at Emerald Bay | 翡翠湾日出 |
| `idea\|lake-tahoe\|Vikingsholm and the Emerald Bay trail\|note` | A steep mile down to the shore | 下到湖边是一英里陡坡 |
| `idea\|lake-tahoe\|Heavenly Gondola\|title` | Heavenly Gondola | 天堂缆车 |
| `idea\|lake-tahoe\|Skiing at Heavenly\|title` | Skiing at Heavenly | 去天堂滑雪场滑雪 |
| `idea\|lake-tahoe\|Skiing at Heavenly\|note` | Lifts right from the village | 从小镇直接坐缆车上山 |
| `idea\|lake-tahoe\|Skiing at Palisades Tahoe\|note` | The 1960 Winter Olympics' valley | 1960 年冬奥会举办地 |
| `idea\|lake-tahoe\|Sand Harbor's clear coves\|title` | Sand Harbor's clear coves | 沙港清澈的湖湾 |
| `idea\|lake-tahoe\|Kayak or paddleboard the lake\|title` | Kayak or paddleboard the lake | 在湖上划皮划艇或桨板 |
| `idea\|lake-tahoe\|Bike the Tahoe East Shore Trail\|title` | Bike the Tahoe East Shore Trail | 骑行太浩湖东岸步道 |
| `idea\|lake-tahoe\|Tahoe City and the Truckee River\|title` | Tahoe City and the Truckee River | 太浩城和特拉基河 |
| `idea\|lake-tahoe\|Eagle Falls hike\|title` | Eagle Falls hike | 鹰瀑徒步 |
| `idea\|lake-tahoe\|Thunderbird Lodge tour\|title` | Thunderbird Lodge tour | 参观雷鸟山庄 |
| `idea\|lake-tahoe\|A stroll through Heavenly Village\|title` | A stroll through Heavenly Village | 漫步天堂村 |
| `idea\|lake-tahoe\|Sunset on the west shore\|title` | Sunset on the west shore | 西岸日落 |
| `idea\|lake-tahoe\|Après-ski in Heavenly Village\|title` | Après-ski in Heavenly Village | 天堂村的滑雪后小酌 |
| `idea\|lake-tahoe\|Stargazing on the shore\|title` | Stargazing on the shore | 湖畔观星 |
| `idea\|lake-tahoe\|Pancakes at a mountain diner\|title` | Pancakes at a mountain diner | 山间小馆的美式松饼 |
| `idea\|lake-tahoe\|An egg-and-chorizo burrito to go\|title` | An egg-and-chorizo burrito to go | 外带一份辣肠鸡蛋卷饼 |
| `idea\|lake-tahoe\|An egg-and-chorizo burrito to go\|note` | Fuel for a ski or hike day | 滑雪或徒步前补充能量 |
| `idea\|lake-tahoe\|Coffee and a scone at a lakeside café\|title` | Coffee and a scone at a lakeside café | 湖畔咖啡馆的咖啡和司康 |
| `idea\|lake-tahoe\|Eggs Benedict at a Tahoe City café\|title` | Eggs Benedict at a Tahoe City café | 太浩城咖啡馆的班尼迪克蛋 |
| `idea\|lake-tahoe\|Hash browns and eggs at a South Lake Tahoe diner\|title` | Hash browns and eggs at a South Lake Tahoe diner | 南太浩湖小馆的薯饼和鸡蛋 |
| `idea\|lake-tahoe\|Fish tacos at a South Lake Tahoe beach grill\|title` | Fish tacos at a South Lake Tahoe beach grill | 南太浩湖海滩烧烤店的鱼肉塔可 |
| `idea\|lake-tahoe\|A deli sandwich packed for the trail\|title` | A deli sandwich packed for the trail | 带去徒步的熟食店三明治 |
| `idea\|lake-tahoe\|Burgers and fries at a lakeside grill\|title` | Burgers and fries at a lakeside grill | 湖畔烧烤店的汉堡和薯条 |
| `idea\|lake-tahoe\|Pizza and a pint at a ski-town pizzeria\|title` | Pizza and a pint at a ski-town pizzeria | 滑雪小镇披萨店的披萨配啤酒 |
| `idea\|lake-tahoe\|A picnic at Sand Harbor\|title` | A picnic at Sand Harbor | 在沙港野餐 |
| `idea\|lake-tahoe\|A picnic at Sand Harbor\|note` | Parking fills early in summer | 夏天停车位很早就满 |
| `idea\|lake-tahoe\|Chili in a bread bowl at a ski lodge\|title` | Chili in a bread bowl at a ski lodge | 滑雪小屋的面包碗辣肉酱 |
| `idea\|lake-tahoe\|Trout or steak at a lakeside restaurant\|title` | Trout or steak at a lakeside restaurant | 湖畔餐厅的鳟鱼或牛排 |
| `idea\|lake-tahoe\|Trout or steak at a lakeside restaurant\|note` | Ask for a window table | 可以要靠窗的位子 |
| `idea\|lake-tahoe\|Burritos and margaritas at a Mexican cantina\|title` | Burritos and margaritas at a Mexican cantina | 墨西哥小酒馆的卷饼和玛格丽特 |
| `idea\|lake-tahoe\|Pub food and a local IPA at a brewpub\|title` | Pub food and a local IPA at a brewpub | 精酿酒馆的简餐和本地 IPA |
| `idea\|lake-tahoe\|Steak with a view at a Stateline casino\|title` | Steak with a view at a Stateline casino | 斯泰特莱恩赌场的景观牛排 |
| `idea\|lake-tahoe\|Seafood with a lake view in Incline Village\|title` | Seafood with a lake view in Incline Village | 因克莱恩村的湖景海鲜 |
| `idea\|mexico-city\|Chapultepec Park at sunrise\|title` | Chapultepec Park at sunrise | 日出时的查普尔特佩克公园 |
| `idea\|mexico-city\|Day trip to Teotihuacan's pyramids\|title` | Day trip to Teotihuacan's pyramids | 特奥蒂瓦坎金字塔一日游 |
| `idea\|mexico-city\|Day trip to Teotihuacan's pyramids\|note` | About an hour by bus from Terminal Norte | 从北部客运站坐巴士约一小时 |
| `idea\|mexico-city\|Templo Mayor and the Zócalo\|title` | Templo Mayor and the Zócalo | 大神庙和宪法广场 |
| `idea\|mexico-city\|Chapultepec Castle\|title` | Chapultepec Castle | 查普尔特佩克城堡 |
| `idea\|mexico-city\|National Museum of Anthropology\|title` | National Museum of Anthropology | 国家人类学博物馆 |
| `idea\|mexico-city\|Frida Kahlo Museum in Coyoacán\|title` | Frida Kahlo Museum in Coyoacán | 科约阿坎的弗里达·卡罗博物馆 |
| `idea\|mexico-city\|Frida Kahlo Museum in Coyoacán\|note` | Book tickets online ahead | 建议提前网上购票 |
| `idea\|mexico-city\|Diego Rivera's murals at the Palacio Nacional\|title` | Diego Rivera's murals at the Palacio Nacional | 国家宫的迭戈·里维拉壁画 |
| `idea\|mexico-city\|Diego Rivera's murals at the Palacio Nacional\|note` | Bring ID to get in | 入场需带身份证件 |
| `idea\|mexico-city\|Palacio de Bellas Artes\|title` | Palacio de Bellas Artes | 美术宫 |
| `idea\|mexico-city\|Xochimilco's trajineras\|title` | Xochimilco's trajineras | 霍奇米尔科的彩色游船 |
| `idea\|mexico-city\|Roma and Condesa's streets\|title` | Roma and Condesa's streets | 罗马区和孔德萨区的街道 |
| `idea\|mexico-city\|Museo Soumaya's silver-tiled building\|title` | Museo Soumaya's silver-tiled building | 索马亚博物馆的银色鳞片外墙 |
| `idea\|mexico-city\|Jacarandas in bloom along Reforma\|title` | Jacarandas in bloom along Reforma | 改革大道上盛开的蓝花楹 |
| `idea\|mexico-city\|Day of the Dead altars and parades\|title` | Day of the Dead altars and parades | 亡灵节祭坛和游行 |
| `idea\|mexico-city\|Sunset from the Torre Latinoamericana\|title` | Sunset from the Torre Latinoamericana | 在拉丁美洲塔看日落 |
| `idea\|mexico-city\|Mariachis at Plaza Garibaldi\|title` | Mariachis at Plaza Garibaldi | 加里波第广场的马里亚奇乐队 |
| `idea\|mexico-city\|Lucha libre at Arena México\|title` | Lucha libre at Arena México | 墨西哥竞技场的面具摔角 |
| `idea\|mexico-city\|Lucha libre at Arena México\|note` | Usually Tuesday and Friday nights | 一般在周二和周五晚上 |
| `idea\|mexico-city\|Chilaquiles at a fonda\|note` | Green or red salsa, with an egg | 配青酱或红酱，加个蛋 |
| `idea\|mexico-city\|Tamales and atole from a street cart\|title` | Tamales and atole from a street cart | 街边小车的玉米粽和热玉米饮 |
| `idea\|mexico-city\|Pan dulce and café de olla at a panadería\|title` | Pan dulce and café de olla at a panadería | 面包房的甜面包和陶罐咖啡 |
| `idea\|mexico-city\|Pan dulce and café de olla at a panadería\|note` | Pick with a tray and tongs | 自己拿托盘和夹子挑 |
| `idea\|mexico-city\|Pastries and coffee at a Roma Norte bakery\|title` | Pastries and coffee at a Roma Norte bakery | 北罗马区面包房的糕点和咖啡 |
| `idea\|mexico-city\|A comida corrida at a fonda\|title` | A comida corrida at a fonda | 家常小馆的平价套餐 |
| `idea\|mexico-city\|A comida corrida at a fonda\|note` | Soup, rice, a main and agua fresca | 汤、米饭、主菜和鲜果水 |
| `idea\|mexico-city\|Quesadillas from a street comal\|title` | Quesadillas from a street comal | 街边铁板烤的墨西哥馅饼 |
| `idea\|mexico-city\|Quesadillas from a street comal\|note` | Cheese isn't a given here; ask | 这里不一定加奶酪，先问清楚 |
| `idea\|mexico-city\|Enchiladas at Café de Tacuba, since 1912\|title` | Enchiladas at Café de Tacuba, since 1912 | 塔库巴咖啡馆的辣酱玉米卷，始于 1912 年 |
| `idea\|mexico-city\|Tuna tostadas at Contramar in Roma Norte\|note` | Book ahead | 建议提前预订 |
| `idea\|mexico-city\|Tostadas at the Mercado de Coyoacán\|title` | Tostadas at the Mercado de Coyoacán | 科约阿坎市场的玉米脆饼 |
| `idea\|mexico-city\|A modern Mexican tasting menu in Polanco\|title` | A modern Mexican tasting menu in Polanco | 波兰科的新派墨西哥菜品鉴套餐 |
| `idea\|mexico-city\|A modern Mexican tasting menu in Polanco\|note` | Book weeks ahead | 要提前几周预订 |
| `idea\|mexico-city\|Tacos de suadero at a late-night taquería\|title` | Tacos de suadero at a late-night taquería | 深夜塔可店的牛胸肉塔可 |
| `idea\|mexico-city\|Pozole at a pozolería\|note` | Add oregano, chile and lime | 加牛至、辣椒和青柠 |
| `idea\|mexico-city\|Mole poblano at a traditional restaurant\|title` | Mole poblano at a traditional restaurant | 传统餐馆的普埃布拉莫莱酱 |
| `idea\|mexico-city\|Botanas and tequila at an old Centro cantina\|title` | Botanas and tequila at an old Centro cantina | 历史中心区老酒馆的小菜和龙舌兰酒 |
| `idea\|mexico-city\|Botanas and tequila at an old Centro cantina\|note` | Some still serve free botanas | 有的还免费送下酒小菜 |
| `idea\|lima\|Malecón cliff walk in Miraflores\|title` | Malecón cliff walk in Miraflores | 米拉弗洛雷斯的海滨悬崖步道 |
| `idea\|lima\|Historic centre and the Plaza Mayor\|title` | Historic centre and the Plaza Mayor | 利马历史中心和武器广场 |
| `idea\|lima\|Larco Museum\|title` | Larco Museum | 拉尔科博物馆 |
| `idea\|lima\|Day trip to Pachacamac's temples\|title` | Day trip to Pachacamac's temples | 帕查卡马克神庙一日游 |
| `idea\|lima\|Day trip to Pachacamac's temples\|note` | About an hour south of the city | 在城南，约一小时车程 |
| `idea\|lima\|Barranco's murals and bridge\|title` | Barranco's murals and bridge | 巴兰科的壁画和叹息桥 |
| `idea\|lima\|San Francisco Monastery's catacombs\|title` | San Francisco Monastery's catacombs | 圣弗朗西斯科修道院的地下墓穴 |
| `idea\|lima\|Paragliding off the Miraflores cliffs\|title` | Paragliding off the Miraflores cliffs | 从米拉弗洛雷斯悬崖起飞玩滑翔伞 |
| `idea\|lima\|Paragliding off the Miraflores cliffs\|note` | Tandem flights, wind permitting | 双人带飞，视风况而定 |
| `idea\|lima\|Parque del Amor\|title` | Parque del Amor | 爱情公园 |
| `idea\|lima\|MALI, the Lima Art Museum\|title` | MALI, the Lima Art Museum | 利马美术馆（MALI） |
| `idea\|lima\|Sunset on the Malecón\|title` | Sunset on the Malecón | 在海滨大道看日落 |
| `idea\|lima\|Bars and peñas in Barranco\|title` | Bars and peñas in Barranco | 巴兰科的酒吧和民谣酒馆 |
| `idea\|lima\|Bars and peñas in Barranco\|note` | Afro-Peruvian music at a peña | 民谣酒馆里有非裔秘鲁音乐 |
| `idea\|lima\|Pan con chicharrón at a sanguchería\|title` | Pan con chicharrón at a sanguchería | 三明治店的炸猪肉面包 |
| `idea\|lima\|Pan con chicharrón at a sanguchería\|note` | With sweet potato and salsa criolla | 配红薯和克里奥尔洋葱酱 |
| `idea\|lima\|A Peruvian tamal from a bakery\|title` | A Peruvian tamal from a bakery | 面包房的秘鲁玉米粽 |
| `idea\|lima\|A Peruvian tamal from a bakery\|note` | Corn dough with chicken or pork | 玉米面团包鸡肉或猪肉 |
| `idea\|lima\|Fresh juice at a market juguería\|title` | Fresh juice at a market juguería | 市场果汁摊的鲜榨果汁 |
| `idea\|lima\|Fresh juice at a market juguería\|note` | Try papaya or maracuyá | 试试木瓜或百香果 |
| `idea\|lima\|Coffee and pastries at a Barranco café\|title` | Coffee and pastries at a Barranco café | 巴兰科咖啡馆的咖啡和糕点 |
| `idea\|lima\|Ceviche at a cevichería\|title` | Ceviche at a cevichería | 海鲜小馆的酸橘汁腌鱼 |
| `idea\|lima\|Ceviche at a cevichería\|note` | Limeños eat it at midday | 利马人习惯中午吃 |
| `idea\|lima\|A set menú at a neighborhood restaurant\|title` | A set menú at a neighborhood restaurant | 街坊餐馆的平价套餐 |
| `idea\|lima\|A set menú at a neighborhood restaurant\|note` | A starter, a main and a drink | 一道前菜、一道主菜和一杯饮料 |
| `idea\|lima\|Lomo saltado at a criollo restaurant\|title` | Lomo saltado at a criollo restaurant | 克里奥尔菜馆的秘鲁炒牛柳 |
| `idea\|lima\|Tiradito at a Miraflores cevichería\|title` | Tiradito at a Miraflores cevichería | 米拉弗洛雷斯海鲜小馆的秘鲁生鱼片 |
| `idea\|lima\|Chifa in Barrio Chino off Calle Capón\|title` | Chifa in Barrio Chino off Calle Capón | 卡蓬街一带唐人街的秘鲁中餐 |
| `idea\|lima\|Chifa in Barrio Chino off Calle Capón\|note` | Chinese-Peruvian cooking | 中国与秘鲁融合的菜式 |
| `idea\|lima\|Pachamanca at a country restaurant near Pachacamac\|note` | Meat and potatoes from an earth oven | 用土窑焖熟的肉和土豆 |
| `idea\|lima\|Japanese-Peruvian Nikkei plates in Miraflores\|title` | Japanese-Peruvian Nikkei plates in Miraflores | 米拉弗洛雷斯的日秘融合菜 |
| `idea\|lima\|Japanese-Peruvian Nikkei plates in Miraflores\|note` | Book ahead at the famous ones | 名店建议提前预订 |
| `idea\|lima\|Anticuchos from a street grill\|title` | Anticuchos from a street grill | 街边烤摊的秘鲁烤串 |
| `idea\|lima\|Anticuchos from a street grill\|note` | Beef heart skewers with potato | 牛心串配土豆 |
| `idea\|lima\|Pollo a la brasa at a pollería\|title` | Pollo a la brasa at a pollería | 烤鸡店的秘鲁炭烤鸡 |
| `idea\|lima\|Pollo a la brasa at a pollería\|note` | With fries and ají sauces | 配薯条和秘鲁辣酱 |
| `idea\|lima\|Arroz chaufa at a neighborhood chifa\|title` | Arroz chaufa at a neighborhood chifa | 街坊秘鲁中餐馆的炒饭 |
| `idea\|lima\|Criollo dishes and pisco sours in Barranco\|title` | Criollo dishes and pisco sours in Barranco | 巴兰科的克里奥尔菜和皮斯科酸酒 |
| `idea\|bangkok\|Wat Arun at sunrise\|title` | Wat Arun at sunrise | 日出时的郑王庙 |
| `idea\|bangkok\|Grand Palace and Wat Phra Kaew\|title` | Grand Palace and Wat Phra Kaew | 大皇宫和玉佛寺 |
| `idea\|bangkok\|Grand Palace and Wat Phra Kaew\|note` | Cover shoulders and knees | 需遮住肩膀和膝盖 |
| `idea\|bangkok\|Wat Pho's reclining Buddha\|title` | Wat Pho's reclining Buddha | 卧佛寺的卧佛 |
| `idea\|bangkok\|Day trip to Ayutthaya's temples\|title` | Day trip to Ayutthaya's temples | 大城古寺一日游 |
| `idea\|bangkok\|Day trip to Ayutthaya's temples\|note` | About 90 minutes north | 向北约 90 分钟 |
| `idea\|bangkok\|Floating market at Damnoen Saduak\|title` | Floating market at Damnoen Saduak | 丹嫩沙多水上市场 |
| `idea\|bangkok\|Floating market at Damnoen Saduak\|note` | Leave early; about two hours away | 早点出发，约两小时车程 |
| `idea\|bangkok\|Jim Thompson House\|title` | Jim Thompson House | 吉姆·汤普森之家 |
| `idea\|bangkok\|Wat Traimit's Golden Buddha\|title` | Wat Traimit's Golden Buddha | 金佛寺的金佛 |
| `idea\|bangkok\|Chao Phraya river boat\|title` | Chao Phraya river boat | 湄南河游船 |
| `idea\|bangkok\|Chatuchak Weekend Market\|title` | Chatuchak Weekend Market | 乍都乍周末市场 |
| `idea\|bangkok\|Chatuchak Weekend Market\|note` | Weekends | 仅周末开放 |
| `idea\|bangkok\|Lumpini Park\|title` | Lumpini Park | 伦披尼公园 |
| `idea\|bangkok\|Golden Mount at Wat Saket\|title` | Golden Mount at Wat Saket | 金山寺的金山 |
| `idea\|bangkok\|Rooftop bar at sunset\|title` | Rooftop bar at sunset | 日落时的高空酒吧 |
| `idea\|bangkok\|Muay Thai fight night\|title` | Muay Thai fight night | 泰拳比赛之夜 |
| `idea\|bangkok\|Loy Krathong lanterns on the river\|title` | Loy Krathong lanterns on the river | 水灯节河上漂流的水灯 |
| `idea\|bangkok\|Jok rice porridge from a street stall\|title` | Jok rice porridge from a street stall | 街边摊的泰式碎米粥 |
| `idea\|bangkok\|Jok rice porridge from a street stall\|note` | With an egg and ginger | 加鸡蛋和姜丝 |
| `idea\|bangkok\|Patongo and soy milk from a morning cart\|title` | Patongo and soy milk from a morning cart | 清晨小推车的泰式油条和豆浆 |
| `idea\|bangkok\|Patongo and soy milk from a morning cart\|note` | Thai fried dough sticks | 就是泰国的油条 |
| `idea\|bangkok\|Grilled pork and sticky rice from a cart\|title` | Grilled pork and sticky rice from a cart | 小推车的烤猪肉串配糯米饭 |
| `idea\|bangkok\|Toast with pandan custard at On Lok Yun, since 1933\|title` | Toast with pandan custard at On Lok Yun, since 1933 | 安乐园的吐司配斑斓酱，始于 1933 年 |
| `idea\|bangkok\|Toast with pandan custard at On Lok Yun, since 1933\|note` | Add pan-fried eggs and Thai coffee | 再加份煎蛋和泰式咖啡 |
| `idea\|bangkok\|Pad thai from a street wok\|title` | Pad thai from a street wok | 街边大锅现炒的泰式炒粉 |
| `idea\|bangkok\|Khao man gai at a chicken rice shop\|title` | Khao man gai at a chicken rice shop | 鸡饭店的泰式鸡油饭 |
| `idea\|bangkok\|Khao man gai at a chicken rice shop\|note` | Hainanese chicken rice | 泰国版的海南鸡饭 |
| `idea\|bangkok\|Pad kra pao at a street stall\|title` | Pad kra pao at a street stall | 街边摊的打抛炒肉 |
| `idea\|bangkok\|Pad kra pao at a street stall\|note` | Holy basil stir-fry; add a fried egg | 打抛叶爆炒，记得加个煎蛋 |
| `idea\|bangkok\|Curry over rice at an Old City khao gaeng shop\|title` | Curry over rice at an Old City khao gaeng shop | 老城区咖喱铺的咖喱盖饭 |
| `idea\|bangkok\|Thai dishes at a Siam mall food court\|title` | Thai dishes at a Siam mall food court | 暹罗商场美食广场的泰国菜 |
| `idea\|bangkok\|Boat noodles at the floating market\|title` | Boat noodles at the floating market | 水上市场的船面 |
| `idea\|bangkok\|Grilled river prawns at an Ayutthaya riverside spot\|title` | Grilled river prawns at an Ayutthaya riverside spot | 大城河边小馆的烤河虾 |
| `idea\|bangkok\|Street food along Yaowarat Road\|title` | Street food along Yaowarat Road | 耀华力路的街头小吃 |
| `idea\|bangkok\|Street food along Yaowarat Road\|note` | Stalls open after dark | 天黑后小摊才开 |
| `idea\|bangkok\|Pad thai at Thip Samai, since 1966\|title` | Pad thai at Thip Samai, since 1966 | 鬼门炒粉的泰式炒粉，始于 1966 年 |
| `idea\|bangkok\|Pad thai at Thip Samai, since 1966\|note` | Expect a queue | 通常要排队 |
| `idea\|bangkok\|Som tam and grilled chicken at an Isaan spot\|title` | Som tam and grilled chicken at an Isaan spot | 伊森小馆的青木瓜沙拉和烤鸡 |
| `idea\|bangkok\|Som tam and grilled chicken at an Isaan spot\|note` | Papaya salad with sticky rice | 就着糯米饭吃 |
| `idea\|bangkok\|Tom yum goong at a family restaurant\|title` | Tom yum goong at a family restaurant | 家庭餐馆的冬阴功汤 |
| `idea\|bangkok\|Tom yum goong at a family restaurant\|note` | The hot and sour prawn soup | 泰式酸辣虾汤 |
| `idea\|bangkok\|Curry crab at Somboon Seafood\|title` | Curry crab at Somboon Seafood | 建兴酒家的咖喱蟹 |
| `idea\|kyoto-osaka\|Fushimi Inari's torii gates at dawn\|title` | Fushimi Inari's torii gates at dawn | 破晓时分的伏见稻荷千本鸟居 |
| `idea\|kyoto-osaka\|Kiyomizu-dera\|title` | Kiyomizu-dera | 清水寺 |
| `idea\|kyoto-osaka\|Arashiyama's bamboo grove\|title` | Arashiyama's bamboo grove | 岚山竹林 |
| `idea\|kyoto-osaka\|Arashiyama's bamboo grove\|note` | Go early to beat the crowds | 早点去，避开人潮 |
| `idea\|kyoto-osaka\|Nijo Castle's nightingale floors\|title` | Nijo Castle's nightingale floors | 二条城的莺声地板 |
| `idea\|kyoto-osaka\|Kinkaku-ji, the Golden Pavilion\|title` | Kinkaku-ji, the Golden Pavilion | 金阁寺 |
| `idea\|kyoto-osaka\|Nara's deer park and Todai-ji\|title` | Nara's deer park and Todai-ji | 奈良公园的小鹿和东大寺 |
| `idea\|kyoto-osaka\|Nara's deer park and Todai-ji\|note` | About 45 minutes by train | 坐火车约 45 分钟 |
| `idea\|kyoto-osaka\|Hanami in Maruyama Park\|title` | Hanami in Maruyama Park | 圆山公园赏樱 |
| `idea\|kyoto-osaka\|Kuromon Market's seafood stalls\|title` | Kuromon Market's seafood stalls | 黑门市场的海鲜摊 |
| `idea\|kyoto-osaka\|Gion's streets and tea houses\|title` | Gion's streets and tea houses | 祇园的街巷和茶屋 |
| `idea\|kyoto-osaka\|Osaka Castle\|title` | Osaka Castle | 大阪城 |
| `idea\|kyoto-osaka\|The Philosopher's Path\|title` | The Philosopher's Path | 哲学之道 |
| `idea\|kyoto-osaka\|Autumn leaves at Tofuku-ji\|title` | Autumn leaves at Tofuku-ji | 东福寺的红叶 |
| `idea\|kyoto-osaka\|Dotonbori's lights and street food\|title` | Dotonbori's lights and street food | 道顿堀的灯火和街头小吃 |
| `idea\|kyoto-osaka\|Pontocho's lantern-lit alley\|title` | Pontocho's lantern-lit alley | 先斗町灯笼映照的小巷 |
| `idea\|kyoto-osaka\|Shinsekai and Tsutenkaku at night\|title` | Shinsekai and Tsutenkaku at night | 夜晚的新世界和通天阁 |
| `idea\|kyoto-osaka\|A morning set at a kissaten\|note` | Thick toast, an egg and coffee | 厚切吐司、鸡蛋和咖啡 |
| `idea\|kyoto-osaka\|Grilled fish, rice and miso at a teishoku shop\|title` | Grilled fish, rice and miso at a teishoku shop | 定食屋的烤鱼、米饭和味噌汤 |
| `idea\|kyoto-osaka\|Onigiri and tea from a konbini\|title` | Onigiri and tea from a konbini | 便利店的饭团和茶 |
| `idea\|kyoto-osaka\|Fresh bread at a Central Kyoto bakery\|title` | Fresh bread at a Central Kyoto bakery | 京都市中心面包店的新鲜面包 |
| `idea\|kyoto-osaka\|Fresh bread at a Central Kyoto bakery\|note` | Kyoto is a big bread town | 京都人特别爱吃面包 |
| `idea\|kyoto-osaka\|Tamagoyaki and skewers at Nishiki Market\|title` | Tamagoyaki and skewers at Nishiki Market | 锦市场的玉子烧和串烧 |
| `idea\|kyoto-osaka\|Tamagoyaki and skewers at Nishiki Market\|note` | Eat at the stall, not while walking | 在摊位前吃，别边走边吃 |
| `idea\|kyoto-osaka\|Yudofu, simmered tofu, by Nanzen-ji\|title` | Yudofu, simmered tofu, by Nanzen-ji | 南禅寺旁的汤豆腐 |
| `idea\|kyoto-osaka\|Soba at a neighborhood noodle shop\|title` | Soba at a neighborhood noodle shop | 街坊面馆的荞麦面 |
| `idea\|kyoto-osaka\|A bento from a department-store food hall\|title` | A bento from a department-store food hall | 百货地下美食街的便当 |
| `idea\|kyoto-osaka\|Kyoto-style ramen at a counter shop\|title` | Kyoto-style ramen at a counter shop | 吧台小店的京都拉面 |
| `idea\|kyoto-osaka\|Inari sushi and kitsune udon by the shrine\|title` | Inari sushi and kitsune udon by the shrine | 神社旁的稻荷寿司和狐狸乌冬面 |
| `idea\|kyoto-osaka\|Inari sushi and kitsune udon by the shrine\|note` | The fox is Inari's messenger | 狐狸是稻荷神的使者 |
| `idea\|kyoto-osaka\|Kakinoha-zushi, Nara's leaf-wrapped sushi\|title` | Kakinoha-zushi, Nara's leaf-wrapped sushi | 奈良的柿叶寿司 |
| `idea\|kyoto-osaka\|Kaiseki in a Gion restaurant\|title` | Kaiseki in a Gion restaurant | 祇园的怀石料理 |
| `idea\|kyoto-osaka\|Kaiseki in a Gion restaurant\|note` | Book ahead | 建议提前预订 |
| `idea\|kyoto-osaka\|Okonomiyaki at a Minami griddle restaurant\|title` | Okonomiyaki at a Minami griddle restaurant | 大阪南区铁板店的大阪烧 |
| `idea\|kyoto-osaka\|Kushikatsu in Shinsekai\|title` | Kushikatsu in Shinsekai | 新世界的炸串 |
| `idea\|kyoto-osaka\|Kushikatsu in Shinsekai\|note` | No double-dipping in the sauce | 酱汁不能蘸第二次 |
| `idea\|kyoto-osaka\|Obanzai, Kyoto home cooking, near Pontocho\|title` | Obanzai, Kyoto home cooking, near Pontocho | 先斗町附近的京都家常菜 |
| `idea\|kyoto-osaka\|Yakitori and beer at an izakaya\|title` | Yakitori and beer at an izakaya | 居酒屋的烤鸡串和啤酒 |
| `idea\|kyoto-osaka\|Sukiyaki with wagyu beef\|title` | Sukiyaki with wagyu beef | 和牛寿喜烧 |
| `idea\|kyoto-osaka\|Gyoza and beer at a gyoza house\|title` | Gyoza and beer at a gyoza house | 饺子馆的煎饺和啤酒 |
| `idea\|hong-kong\|Victoria Peak at sunrise\|title` | Victoria Peak at sunrise | 日出时的太平山顶 |
| `idea\|hong-kong\|The Big Buddha and Ngong Ping\|title` | The Big Buddha and Ngong Ping | 天坛大佛和昂坪 |
| `idea\|hong-kong\|The Big Buddha and Ngong Ping\|note` | Cable car from Tung Chung | 从东涌坐缆车上山 |
| `idea\|hong-kong\|Day trip to Macau\|title` | Day trip to Macau | 澳门一日游 |
| `idea\|hong-kong\|Tai Kwun's restored police compound\|title` | Tai Kwun's restored police compound | 大馆：修复一新的旧中区警署 |
| `idea\|hong-kong\|Star Ferry across the harbour\|title` | Star Ferry across the harbour | 乘天星小轮横渡维港 |
| `idea\|hong-kong\|Man Mo Temple\|title` | Man Mo Temple | 文武庙 |
| `idea\|hong-kong\|The Mid-Levels Escalator up through Soho\|title` | The Mid-Levels Escalator up through Soho | 坐半山扶梯穿过苏豪区 |
| `idea\|hong-kong\|Dragon's Back hike\|title` | Dragon's Back hike | 龙脊徒步 |
| `idea\|hong-kong\|Stanley Market and beach\|title` | Stanley Market and beach | 赤柱市集和海滩 |
| `idea\|hong-kong\|M+ museum in West Kowloon\|title` | M+ museum in West Kowloon | 西九龙的 M+ 博物馆 |
| `idea\|hong-kong\|Symphony of Lights from Tsim Sha Tsui\|title` | Symphony of Lights from Tsim Sha Tsui | 在尖沙咀看幻彩咏香江 |
| `idea\|hong-kong\|Temple Street Night Market\|title` | Temple Street Night Market | 庙街夜市 |
| `idea\|hong-kong\|Lan Kwai Fong's bars\|title` | Lan Kwai Fong's bars | 兰桂坊的酒吧 |
| `idea\|hong-kong\|Dim sum at a Cantonese teahouse\|title` | Dim sum at a Cantonese teahouse | 粤式茶楼的点心 |
| `idea\|hong-kong\|Dim sum at a Cantonese teahouse\|note` | Order har gow and siu mai | 点虾饺和烧卖 |
| `idea\|hong-kong\|Milk tea and a pineapple bun at a cha chaan teng\|title` | Milk tea and a pineapple bun at a cha chaan teng | 茶餐厅的奶茶和菠萝包 |
| `idea\|hong-kong\|Congee and fried dough at a congee shop\|title` | Congee and fried dough at a congee shop | 粥店的粥和油条 |
| `idea\|hong-kong\|Egg tarts at Tai Cheong Bakery\|title` | Egg tarts at Tai Cheong Bakery | 泰昌饼家的蛋挞 |
| `idea\|hong-kong\|Roast goose over rice at a siu mei shop\|title` | Roast goose over rice at a siu mei shop | 烧味店的烧鹅饭 |
| `idea\|hong-kong\|Wonton noodles at a noodle shop\|title` | Wonton noodles at a noodle shop | 面店的云吞面 |
| `idea\|hong-kong\|Baked pork chop rice at a cha chaan teng\|title` | Baked pork chop rice at a cha chaan teng | 茶餐厅的焗猪扒饭 |
| `idea\|hong-kong\|Beef brisket noodles at Kau Kee on Gough Street\|title` | Beef brisket noodles at Kau Kee on Gough Street | 歌赋街九记的牛腩面 |
| `idea\|hong-kong\|Beef brisket noodles at Kau Kee on Gough Street\|note` | Expect to share a table | 常要拼桌 |
| `idea\|hong-kong\|Seafood or pub food on Stanley's waterfront\|title` | Seafood or pub food on Stanley's waterfront | 赤柱海滨的海鲜或酒吧小吃 |
| `idea\|hong-kong\|Vegetarian plates at Po Lin Monastery\|title` | Vegetarian plates at Po Lin Monastery | 宝莲禅寺的斋菜 |
| `idea\|hong-kong\|Pork chop buns and egg tarts in Macau\|title` | Pork chop buns and egg tarts in Macau | 澳门的猪扒包和葡挞 |
| `idea\|hong-kong\|Cantonese seafood and roast meats in Central\|title` | Cantonese seafood and roast meats in Central | 中环的粤式海鲜和烧味 |
| `idea\|hong-kong\|Claypot rice by Temple Street\|title` | Claypot rice by Temple Street | 庙街旁的煲仔饭 |
| `idea\|hong-kong\|Claypot rice by Temple Street\|note` | A winter favorite | 冬天最受欢迎 |
| `idea\|hong-kong\|Hot pot with beef and fish balls\|title` | Hot pot with beef and fish balls | 牛肉鱼丸火锅 |
| `idea\|hong-kong\|Typhoon shelter crab with garlic and chili\|title` | Typhoon shelter crab with garlic and chili | 蒜香辣味的避风塘炒蟹 |
| `idea\|hong-kong\|Steamed fish and stir-fries at a Cantonese restaurant\|title` | Steamed fish and stir-fries at a Cantonese restaurant | 粤菜馆的清蒸鱼和小炒 |
| `idea\|new-orleans\|French Quarter walk and Jackson Square\|title` | French Quarter walk and Jackson Square | 漫步法国区和杰克逊广场 |
| `idea\|new-orleans\|National WWII Museum\|title` | National WWII Museum | 国家二战博物馆 |
| `idea\|new-orleans\|Garden District mansions by streetcar\|title` | Garden District mansions by streetcar | 坐有轨电车看花园区豪宅 |
| `idea\|new-orleans\|Swamp tour\|title` | Swamp tour | 沼泽探秘游 |
| `idea\|new-orleans\|Swamp tour\|note` | Many tours pick you up in the city | 很多团可在市区接送 |
| `idea\|new-orleans\|St. Louis Cemetery No. 1 tour\|title` | St. Louis Cemetery No. 1 tour | 圣路易斯 1 号公墓导览 |
| `idea\|new-orleans\|St. Louis Cemetery No. 1 tour\|note` | Only with a licensed guide | 只能跟持证导游进入 |
| `idea\|new-orleans\|Steamboat cruise on the Mississippi\|title` | Steamboat cruise on the Mississippi | 密西西比河蒸汽船游览 |
| `idea\|new-orleans\|City Park and the New Orleans Museum of Art\|title` | City Park and the New Orleans Museum of Art | 城市公园和新奥尔良艺术博物馆 |
| `idea\|new-orleans\|Mardi Gras parades\|title` | Mardi Gras parades | 狂欢节游行 |
| `idea\|new-orleans\|Jazz Fest at the Fair Grounds\|title` | Jazz Fest at the Fair Grounds | 博览会赛马场的爵士音乐节 |
| `idea\|new-orleans\|Preservation Hall jazz\|note` | Book ahead; shows sell out | 建议提前订票，常会售罄 |
| `idea\|new-orleans\|Live music on Frenchmen Street\|title` | Live music on Frenchmen Street | 法国人街的现场音乐 |
| `idea\|new-orleans\|A ghost tour of the French Quarter\|title` | A ghost tour of the French Quarter | 法国区闹鬼之旅 |
| `idea\|new-orleans\|Beignets and café au lait at Café du Monde\|title` | Beignets and café au lait at Café du Monde | 世界咖啡馆的法式甜甜圈和牛奶咖啡 |
| `idea\|new-orleans\|Beignets and café au lait at Café du Monde\|note` | They come three to an order | 一份三个 |
| `idea\|new-orleans\|Grillades and grits, a Creole classic\|title` | Grillades and grits, a Creole classic | 克里奥尔经典：烩肉片配玉米粥 |
| `idea\|new-orleans\|Pain perdu, Creole French toast\|title` | Pain perdu, Creole French toast | 克里奥尔式法式吐司 |
| `idea\|new-orleans\|Coffee and pastries on Magazine Street\|title` | Coffee and pastries on Magazine Street | 杂志街的咖啡和糕点 |
| `idea\|new-orleans\|A po'boy or a bowl of gumbo\|title` | A po'boy or a bowl of gumbo | 穷小子三明治或一碗秋葵浓汤 |
| `idea\|new-orleans\|A po'boy or a bowl of gumbo\|note` | Dressed: lettuce, tomato and mayo | “全配”是加生菜、番茄和蛋黄酱 |
| `idea\|new-orleans\|Red beans and rice\|title` | Red beans and rice | 红豆配米饭 |
| `idea\|new-orleans\|Red beans and rice\|note` | A Monday tradition | 周一的传统 |
| `idea\|new-orleans\|Jambalaya at a Creole café\|title` | Jambalaya at a Creole café | 克里奥尔小馆的什锦饭 |
| `idea\|new-orleans\|Boiled crawfish by the pound\|title` | Boiled crawfish by the pound | 按磅卖的水煮小龙虾 |
| `idea\|new-orleans\|Turtle soup at Commander's Palace\|note` | Dress up a little | 穿得稍正式些 |
| `idea\|new-orleans\|Creole classics at an old French Quarter restaurant\|title` | Creole classics at an old French Quarter restaurant | 法国区老餐馆的克里奥尔经典菜 |
| `idea\|new-orleans\|Creole classics at an old French Quarter restaurant\|note` | Antoine's dates from 1840 | 安托万餐厅始于 1840 年 |
| `idea\|new-orleans\|Chargrilled oysters at an oyster bar\|title` | Chargrilled oysters at an oyster bar | 生蚝吧的炭烤生蚝 |
| `idea\|new-orleans\|Barbecue shrimp, New Orleans style\|title` | Barbecue shrimp, New Orleans style | 新奥尔良式“烧烤虾” |
| `idea\|new-orleans\|Barbecue shrimp, New Orleans style\|note` | Not barbecue: butter and black pepper | 不是烧烤，是黄油黑胡椒煮虾 |
| `idea\|new-orleans\|Crawfish étouffée at a Cajun café\|title` | Crawfish étouffée at a Cajun café | 卡津小馆的小龙虾浓汁烩 |
| `idea\|new-orleans\|Cajun plates in the Warehouse District\|title` | Cajun plates in the Warehouse District | 仓库区的卡津菜 |
| `idea\|rome\|Trevi Fountain before the crowds\|title` | Trevi Fountain before the crowds | 赶在人潮前看特雷维喷泉 |
| `idea\|rome\|Colosseum and the Roman Forum\|title` | Colosseum and the Roman Forum | 古罗马斗兽场和古罗马广场 |
| `idea\|rome\|Colosseum and the Roman Forum\|note` | Book a timed entry ahead | 提前预约入场时段 |
| `idea\|rome\|Vatican Museums and the Sistine Chapel\|title` | Vatican Museums and the Sistine Chapel | 梵蒂冈博物馆和西斯廷礼拜堂 |
| `idea\|rome\|Vatican Museums and the Sistine Chapel\|note` | Book ahead | 建议提前预订 |
| `idea\|rome\|Day trip to Tivoli's Villa d'Este and Hadrian's Villa\|title` | Day trip to Tivoli's Villa d'Este and Hadrian's Villa | 蒂沃利埃斯特庄园和哈德良别墅一日游 |
| `idea\|rome\|Day trip to Tivoli's Villa d'Este and Hadrian's Villa\|note` | About an hour by train or bus | 坐火车或巴士约一小时 |
| `idea\|rome\|St. Peter's Basilica\|title` | St. Peter's Basilica | 圣彼得大教堂 |
| `idea\|rome\|St. Peter's Basilica\|note` | Cover shoulders and knees | 需遮住肩膀和膝盖 |
| `idea\|rome\|The Pantheon\|title` | The Pantheon | 万神殿 |
| `idea\|rome\|Capitoline Museums\|title` | Capitoline Museums | 卡比托利欧博物馆 |
| `idea\|rome\|Borghese Gallery and gardens\|title` | Borghese Gallery and gardens | 博尔盖塞美术馆和花园 |
| `idea\|rome\|Borghese Gallery and gardens\|note` | Entry is timed; book ahead | 分时段入场，需提前预订 |
| `idea\|rome\|Spanish Steps and Via Condotti\|title` | Spanish Steps and Via Condotti | 西班牙台阶和孔多蒂街 |
| `idea\|rome\|Palatine Hill\|title` | Palatine Hill | 帕拉蒂尼山 |
| `idea\|rome\|Trastevere's lanes and Santa Maria in Trastevere\|title` | Trastevere's lanes and Santa Maria in Trastevere | 特拉斯提弗列的小巷和圣母大殿 |
| `idea\|rome\|Sunset from the Gianicolo\|title` | Sunset from the Gianicolo | 在贾尼科洛山看日落 |
| `idea\|rome\|Aperitivo in Campo de' Fiori\|title` | Aperitivo in Campo de' Fiori | 鲜花广场的餐前酒 |
| `idea\|rome\|Gelato in a lit-up Piazza Navona\|title` | Gelato in a lit-up Piazza Navona | 在灯火通明的纳沃纳广场吃冰淇淋 |
| `idea\|rome\|Cornetto and cappuccino at a bar\|title` | Cornetto and cappuccino at a bar | 咖啡吧的意式牛角包和卡布奇诺 |
| `idea\|rome\|Cornetto and cappuccino at a bar\|note` | Stand at the counter like a Roman | 像罗马人一样站在吧台前喝 |
| `idea\|rome\|Maritozzo with whipped cream at a pasticceria\|note` | Rome's cream-filled bun | 罗马特色奶油夹心面包 |
| `idea\|rome\|Pizza bianca from a forno\|title` | Pizza bianca from a forno | 烘焙坊的白披萨 |
| `idea\|rome\|Pizza bianca from a forno\|note` | Warm, plain and salty | 温热、朴素、咸香 |
| `idea\|rome\|Coffee at Sant'Eustachio by the Pantheon\|note` | Try the gran caffè | 试试招牌“大咖啡” |
| `idea\|rome\|Carbonara at a Trastevere trattoria\|title` | Carbonara at a Trastevere trattoria | 特拉斯提弗列小馆的培根蛋酱意面 |
| `idea\|rome\|Pizza al taglio, sold by weight\|title` | Pizza al taglio, sold by weight | 按重量卖的罗马切块披萨 |
| `idea\|rome\|Supplì, Rome's fried rice balls\|title` | Supplì, Rome's fried rice balls | 罗马炸饭团 |
| `idea\|rome\|Cacio e pepe at a trattoria\|title` | Cacio e pepe at a trattoria | 家常小馆的黑胡椒奶酪意面 |
| `idea\|rome\|Fried artichokes in the Jewish Ghetto\|title` | Fried artichokes in the Jewish Ghetto | 犹太区的炸洋蓟 |
| `idea\|rome\|Fried artichokes in the Jewish Ghetto\|note` | Best in spring | 春天最好吃 |
| `idea\|rome\|Pasta at a Tivoli trattoria\|title` | Pasta at a Tivoli trattoria | 蒂沃利小馆的意面 |
| `idea\|rome\|Saltimbocca alla romana\|title` | Saltimbocca alla romana | 罗马式鼠尾草火腿小牛肉卷 |
| `idea\|rome\|Coda alla vaccinara, Roman oxtail stew\|title` | Coda alla vaccinara, Roman oxtail stew | 罗马式炖牛尾 |
| `idea\|rome\|Abbacchio, roast lamb, at a Centro trattoria\|title` | Abbacchio, roast lamb, at a Centro trattoria | 历史中心区小馆的烤乳羊 |
| `idea\|rome\|Thin Roman pizza at a Trastevere pizzeria\|title` | Thin Roman pizza at a Trastevere pizzeria | 特拉斯提弗列披萨店的罗马薄底披萨 |
| `idea\|athens\|The Acropolis at opening\|title` | The Acropolis at opening | 一开门就去卫城 |
| `idea\|athens\|The Acropolis at opening\|note` | Beat the heat and the crowds | 避开高温和人潮 |
| `idea\|athens\|Acropolis Museum\|title` | Acropolis Museum | 卫城博物馆 |
| `idea\|athens\|Ancient Agora and the Temple of Hephaestus\|title` | Ancient Agora and the Temple of Hephaestus | 古市集和赫菲斯托斯神庙 |
| `idea\|athens\|Plaka's old streets\|title` | Plaka's old streets | 普拉卡的老街 |
| `idea\|athens\|National Archaeological Museum\|title` | National Archaeological Museum | 国家考古博物馆 |
| `idea\|athens\|Roman Agora and the Tower of the Winds\|title` | Roman Agora and the Tower of the Winds | 罗马市集和风之塔 |
| `idea\|athens\|Panathenaic Stadium\|title` | Panathenaic Stadium | 帕纳辛纳克体育场 |
| `idea\|athens\|National Garden and the guard change at Syntagma\|title` | National Garden and the guard change at Syntagma | 国家花园和宪法广场卫兵换岗 |
| `idea\|athens\|Psyrri's street art and workshops\|title` | Psyrri's street art and workshops | 普西里的街头艺术和手工作坊 |
| `idea\|athens\|Beach afternoon on the Athens Riviera\|title` | Beach afternoon on the Athens Riviera | 在雅典里维埃拉的海滩度过午后 |
| `idea\|athens\|Cape Sounion's Temple of Poseidon at sunset\|title` | Cape Sounion's Temple of Poseidon at sunset | 日落时的苏尼翁角波塞冬神庙 |
| `idea\|athens\|Cape Sounion's Temple of Poseidon at sunset\|note` | About 90 minutes by car or bus | 开车或坐巴士约 90 分钟 |
| `idea\|athens\|Sunset from Lycabettus Hill\|title` | Sunset from Lycabettus Hill | 在利卡维多斯山看日落 |
| `idea\|athens\|Rooftop bar facing the Acropolis\|title` | Rooftop bar facing the Acropolis | 正对卫城的屋顶酒吧 |
| `idea\|athens\|Koulouri, a sesame bread ring, from a cart\|title` | Koulouri, a sesame bread ring, from a cart | 小推车的芝麻面包圈 |
| `idea\|athens\|Bougatsa, a filo pie\|note` | Sweet with custard, or savory | 有甜的奶油馅，也有咸的 |
| `idea\|athens\|Greek yogurt with thyme honey at a café\|title` | Greek yogurt with thyme honey at a café | 咖啡馆的希腊酸奶配百里香蜂蜜 |
| `idea\|athens\|Spanakopita and a freddo espresso at a bakery\|title` | Spanakopita and a freddo espresso at a bakery | 面包店的菠菜派和冰浓缩咖啡 |
| `idea\|athens\|Souvlaki in Monastiraki\|title` | Souvlaki in Monastiraki | 莫纳斯提拉奇的希腊烤肉串 |
| `idea\|athens\|Souvlaki in Monastiraki\|note` | Pork in pita with tzatziki | 皮塔饼夹猪肉配酸奶黄瓜酱 |
| `idea\|athens\|Moussaka at a mageirio, a Greek cookhouse\|title` | Moussaka at a mageirio, a Greek cookhouse | 希腊家常菜馆的穆萨卡 |
| `idea\|athens\|Gyros pita from a souvlaki shop\|title` | Gyros pita from a souvlaki shop | 烤肉串店的旋转烤肉皮塔饼 |
| `idea\|athens\|Gemista, stuffed tomatoes and peppers\|title` | Gemista, stuffed tomatoes and peppers | 希腊酿番茄和甜椒 |
| `idea\|athens\|Mezedes on a Plaka taverna terrace\|title` | Mezedes on a Plaka taverna terrace | 普拉卡小酒馆露台上的希腊小菜 |
| `idea\|athens\|Grilled fish at a seaside taverna\|title` | Grilled fish at a seaside taverna | 海边小酒馆的烤鱼 |
| `idea\|athens\|Mezedes at a taverna in Psyrri\|title` | Mezedes at a taverna in Psyrri | 普西里小酒馆的希腊小菜 |
| `idea\|athens\|Mezedes at a taverna in Psyrri\|note` | Share plates and a carafe of wine | 几道小菜分着吃，配一壶葡萄酒 |
| `idea\|athens\|Lamb kleftiko at a Plaka taverna\|title` | Lamb kleftiko at a Plaka taverna | 普拉卡小酒馆的焖烤羊肉 |
| `idea\|athens\|Grilled octopus and ouzo at an ouzeri\|title` | Grilled octopus and ouzo at an ouzeri | 乌佐酒馆的烤章鱼和乌佐酒 |
| `idea\|athens\|Paidakia, lamb chops, at a psistaria\|title` | Paidakia, lamb chops, at a psistaria | 烧烤馆的希腊烤羊排 |
| `idea\|athens\|Pastitsio at a neighborhood taverna\|title` | Pastitsio at a neighborhood taverna | 街坊小酒馆的希腊千层面 |
| `idea\|athens\|Modern Greek plates in Kolonaki\|title` | Modern Greek plates in Kolonaki | 科洛纳基的新派希腊菜 |
| `idea\|athens\|Fresh fish at a taverna below the temple\|title` | Fresh fish at a taverna below the temple | 神庙下小酒馆的鲜鱼 |
| `idea\|cairo\|Pyramids of Giza at opening\|title` | Pyramids of Giza at opening | 一开门就去吉萨金字塔 |
| `idea\|cairo\|The Grand Egyptian Museum\|title` | The Grand Egyptian Museum | 大埃及博物馆 |
| `idea\|cairo\|Saqqara and the Step Pyramid\|title` | Saqqara and the Step Pyramid | 萨卡拉和阶梯金字塔 |
| `idea\|cairo\|Saqqara and the Step Pyramid\|note` | Pair it with Memphis and Dahshur | 可与孟菲斯、代赫舒尔同游 |
| `idea\|cairo\|The Egyptian Museum in Tahrir Square\|title` | The Egyptian Museum in Tahrir Square | 解放广场的埃及博物馆 |
| `idea\|cairo\|Islamic Cairo and Al-Azhar Mosque\|title` | Islamic Cairo and Al-Azhar Mosque | 伊斯兰开罗和爱资哈尔清真寺 |
| `idea\|cairo\|Islamic Cairo and Al-Azhar Mosque\|note` | Dress modestly for the mosques | 进清真寺要穿着得体 |
| `idea\|cairo\|Khan el-Khalili bazaar\|title` | Khan el-Khalili bazaar | 汗哈利利市场 |
| `idea\|cairo\|Citadel of Saladin\|title` | Citadel of Saladin | 萨拉丁城堡 |
| `idea\|cairo\|Coptic Cairo's churches\|title` | Coptic Cairo's churches | 科普特开罗的教堂 |
| `idea\|cairo\|Al-Azhar Park's gardens over the old city\|title` | Al-Azhar Park's gardens over the old city | 俯瞰老城的爱资哈尔公园 |
| `idea\|cairo\|Felucca sail on the Nile at sunset\|title` | Felucca sail on the Nile at sunset | 日落时坐三角帆船游尼罗河 |
| `idea\|cairo\|Sound and light show at the pyramids\|title` | Sound and light show at the pyramids | 金字塔声光秀 |
| `idea\|cairo\|Tanoura dancers at the Wikala of al-Ghuri\|note` | A few nights a week | 每周有几晚演出 |
| `idea\|cairo\|Cairo Tower at night\|title` | Cairo Tower at night | 夜晚的开罗塔 |
| `idea\|cairo\|Ful medames and taameya from a street cart\|note` | Fava beans and Egyptian falafel | 蚕豆和埃及版的炸豆丸子 |
| `idea\|cairo\|Feteer meshaltet, a flaky layered pie\|title` | Feteer meshaltet, a flaky layered pie | 埃及千层酥饼 |
| `idea\|cairo\|Feteer meshaltet, a flaky layered pie\|note` | With honey or cheese | 配蜂蜜或奶酪 |
| `idea\|cairo\|Basterma and eggs with baladi bread\|title` | Basterma and eggs with baladi bread | 风干牛肉炒蛋配埃及大饼 |
| `idea\|cairo\|Koshari from a koshari shop\|title` | Koshari from a koshari shop | 专门店的库沙里 |
| `idea\|cairo\|Koshari from a koshari shop\|note` | Rice, lentils, pasta and fried onions | 米饭、扁豆、意面和炸洋葱 |
| `idea\|cairo\|Hawawshi, spiced meat baked in bread\|title` | Hawawshi, spiced meat baked in bread | 埃及香料肉馅烤饼 |
| `idea\|cairo\|Molokhia with chicken and rice\|title` | Molokhia with chicken and rice | 帝王菜汤配鸡肉和米饭 |
| `idea\|cairo\|Stuffed pigeon near Al-Azhar\|title` | Stuffed pigeon near Al-Azhar | 爱资哈尔附近的酿鸽子 |
| `idea\|cairo\|Grilled plates with a view of the pyramids\|title` | Grilled plates with a view of the pyramids | 金字塔景观餐厅的烤肉拼盘 |
| `idea\|cairo\|A Nile cruise with a buffet and a tanoura show\|title` | A Nile cruise with a buffet and a tanoura show | 尼罗河游船自助餐和旋转舞表演 |
| `idea\|cairo\|Mahshi, stuffed vine leaves and peppers\|title` | Mahshi, stuffed vine leaves and peppers | 酿葡萄叶和酿甜椒 |
| `idea\|cairo\|Mixed grill near Al-Hussein Mosque\|title` | Mixed grill near Al-Hussein Mosque | 侯赛因清真寺附近的什锦烤肉 |
| `idea\|cairo\|Mezze and grills in Zamalek\|title` | Mezze and grills in Zamalek | 扎马雷克的中东小菜和烤肉 |
| `idea\|prague\|Charles Bridge at dawn\|title` | Charles Bridge at dawn | 破晓时的查理大桥 |
| `idea\|prague\|Prague Castle and St. Vitus Cathedral\|title` | Prague Castle and St. Vitus Cathedral | 布拉格城堡和圣维特大教堂 |
| `idea\|prague\|Old Town Square and the Astronomical Clock\|title` | Old Town Square and the Astronomical Clock | 老城广场和天文钟 |
| `idea\|prague\|Day trip to Kutná Hora's bone chapel\|title` | Day trip to Kutná Hora's bone chapel | 库特纳霍拉人骨教堂一日游 |
| `idea\|prague\|Day trip to Kutná Hora's bone chapel\|note` | About an hour by train | 坐火车约一小时 |
| `idea\|prague\|The Jewish Quarter's synagogues\|title` | The Jewish Quarter's synagogues | 犹太区的犹太会堂 |
| `idea\|prague\|The Jewish Quarter's synagogues\|note` | Closed on Saturdays | 周六不开放 |
| `idea\|prague\|Petřín Hill and its lookout tower\|title` | Petřín Hill and its lookout tower | 佩特任山和瞭望塔 |
| `idea\|prague\|Strahov Monastery's library\|title` | Strahov Monastery's library | 斯特拉霍夫修道院图书馆 |
| `idea\|prague\|Vyšehrad fortress\|title` | Vyšehrad fortress | 高堡要塞 |
| `idea\|prague\|Wenceslas Square\|title` | Wenceslas Square | 瓦茨拉夫广场 |
| `idea\|prague\|Malá Strana's lanes and the Lennon Wall\|title` | Malá Strana's lanes and the Lennon Wall | 小城的街巷和列侬墙 |
| `idea\|prague\|Letná Park's beer garden\|title` | Letná Park's beer garden | 莱特纳公园的啤酒花园 |
| `idea\|prague\|Christmas markets in the Old Town\|title` | Christmas markets in the Old Town | 老城的圣诞市集 |
| `idea\|prague\|Vltava river cruise at sunset\|title` | Vltava river cruise at sunset | 日落时的伏尔塔瓦河游船 |
| `idea\|prague\|Classical concert in a church\|title` | Classical concert in a church | 教堂里的古典音乐会 |
| `idea\|prague\|Koláče and coffee at a bakery\|title` | Koláče and coffee at a bakery | 面包房的捷克圆酥饼和咖啡 |
| `idea\|prague\|Koláče and coffee at a bakery\|note` | Round pastries with poppy seed or curd | 圆形酥饼，夹罂粟籽或凝乳馅 |
| `idea\|prague\|Chlebíčky, open sandwiches, from a deli\|title` | Chlebíčky, open sandwiches, from a deli | 熟食店的捷克开放式三明治 |
| `idea\|prague\|Hemenex, Czech ham and eggs, at a café\|title` | Hemenex, Czech ham and eggs, at a café | 咖啡馆的捷克火腿煎蛋 |
| `idea\|prague\|Eggs and coffee at Café Louvre, since 1902\|title` | Eggs and coffee at Café Louvre, since 1902 | 卢浮咖啡馆的鸡蛋和咖啡，始于 1902 年 |
| `idea\|prague\|Svíčková at a Czech pub\|note` | Beef in cream sauce with dumplings | 奶油酱牛肉配面包团子 |
| `idea\|prague\|Goulash with bread dumplings\|title` | Goulash with bread dumplings | 古拉什炖肉配面包团子 |
| `idea\|prague\|Smažený sýr, fried cheese with tartar sauce\|title` | Smažený sýr, fried cheese with tartar sauce | 炸奶酪配塔塔酱 |
| `idea\|prague\|The polední menu at an Old Town pub\|note` | A set soup and main at midday | 中午供应的汤加主菜套餐 |
| `idea\|prague\|Beer and goulash at Strahov's monastery brewery\|title` | Beer and goulash at Strahov's monastery brewery | 斯特拉霍夫修道院酒坊的啤酒和古拉什 |
| `idea\|prague\|Czech plates in Kutná Hora's old town\|title` | Czech plates in Kutná Hora's old town | 库特纳霍拉老城的捷克菜 |
| `idea\|prague\|Roast pork and dumplings at a beer hall\|title` | Roast pork and dumplings at a beer hall | 啤酒馆的烤猪肉配面包团子 |
| `idea\|prague\|Roast pork and dumplings at a beer hall\|note` | Vepřo knedlo zelo, with sauerkraut | 捷克名菜“猪肉、团子和酸菜” |
| `idea\|prague\|Pečené koleno, roast pork knuckle\|title` | Pečené koleno, roast pork knuckle | 捷克烤猪肘 |
| `idea\|prague\|Roast duck with red cabbage and dumplings\|title` | Roast duck with red cabbage and dumplings | 烤鸭配紫甘蓝和面包团子 |
| `idea\|prague\|Czech food and dark lager at U Fleků\|note` | Brewing since 1499 | 自 1499 年起酿酒 |
| `idea\|prague\|Tank Pilsner and pub food in the Old Town\|title` | Tank Pilsner and pub food in the Old Town | 老城的大罐鲜酿比尔森和酒馆小吃 |
| `idea\|prague\|Czech cooking in a Malá Strana cellar\|title` | Czech cooking in a Malá Strana cellar | 小城地窖餐馆的捷克菜 |
| `idea\|vienna\|Schönbrunn's gardens at opening\|title` | Schönbrunn's gardens at opening | 一开门就逛美泉宫花园 |
| `idea\|vienna\|Schönbrunn Palace\|title` | Schönbrunn Palace | 美泉宫 |
| `idea\|vienna\|Schönbrunn Palace\|note` | Tickets are timed; book ahead | 门票分时段，需提前预订 |
| `idea\|vienna\|St. Stephen's Cathedral\|title` | St. Stephen's Cathedral | 圣斯蒂芬大教堂 |
| `idea\|vienna\|Day trip to the Wachau and Melk Abbey\|title` | Day trip to the Wachau and Melk Abbey | 瓦豪河谷和梅尔克修道院一日游 |
| `idea\|vienna\|Day trip to the Wachau and Melk Abbey\|note` | About an hour by train to Melk | 坐火车到梅尔克约一小时 |
| `idea\|vienna\|The Hofburg and the Sisi Museum\|title` | The Hofburg and the Sisi Museum | 霍夫堡宫和茜茜公主博物馆 |
| `idea\|vienna\|Kunsthistorisches Museum\|title` | Kunsthistorisches Museum | 艺术史博物馆 |
| `idea\|vienna\|Coffee and cake at a classic café\|title` | Coffee and cake at a classic café | 老牌咖啡馆的咖啡和蛋糕 |
| `idea\|vienna\|Coffee and cake at a classic café\|note` | Try Sachertorte or apple strudel | 试试萨赫蛋糕或苹果卷 |
| `idea\|vienna\|The Belvedere and Klimt's The Kiss\|title` | The Belvedere and Klimt's The Kiss | 美景宫和克里姆特的《吻》 |
| `idea\|vienna\|Naschmarkt\|title` | Naschmarkt | 纳旭市场 |
| `idea\|vienna\|Naschmarkt\|note` | Closed on Sundays | 周日休市 |
| `idea\|vienna\|The Prater and its giant Ferris wheel\|title` | The Prater and its giant Ferris wheel | 普拉特公园和摩天轮 |
| `idea\|vienna\|Vineyard walk from Grinzing up the Kahlenberg\|title` | Vineyard walk from Grinzing up the Kahlenberg | 从格林津穿过葡萄园登卡伦山 |
| `idea\|vienna\|Opera, or a concert at the Musikverein\|title` | Opera, or a concert at the Musikverein | 看歌剧，或去金色大厅听音乐会 |
| `idea\|vienna\|Opera, or a concert at the Musikverein\|note` | Opera standing places sell on the day | 歌剧站票当天发售 |
| `idea\|vienna\|Christmas markets at the Rathaus\|title` | Christmas markets at the Rathaus | 市政厅前的圣诞市集 |
| `idea\|vienna\|Bars along the Danube Canal\|title` | Bars along the Danube Canal | 多瑙运河沿岸的酒吧 |
| `idea\|vienna\|A Melange and a buttered Kaisersemmel\|title` | A Melange and a buttered Kaisersemmel | 米朗琪咖啡配黄油凯撒面包 |
| `idea\|vienna\|A Melange and a buttered Kaisersemmel\|note` | The Viennese café classic | 维也纳咖啡馆的经典搭配 |
| `idea\|vienna\|Soft eggs in a glass at a coffee house\|title` | Soft eggs in a glass at a coffee house | 咖啡馆的玻璃杯溏心蛋 |
| `idea\|vienna\|Topfengolatsche, a quark pastry, at a bakery\|title` | Topfengolatsche, a quark pastry, at a bakery | 面包房的凝乳奶酪酥 |
| `idea\|vienna\|Eggs and coffee at a Naschmarkt café\|title` | Eggs and coffee at a Naschmarkt café | 纳旭市场咖啡馆的鸡蛋和咖啡 |
| `idea\|vienna\|A plate-sized schnitzel at Figlmüller\|note` | Since 1905 | 始于 1905 年 |
| `idea\|vienna\|Tafelspitz, boiled beef with apple horseradish\|title` | Tafelspitz, boiled beef with apple horseradish | 维也纳清炖牛肉配苹果辣根酱 |
| `idea\|vienna\|Würstel from a Würstelstand\|title` | Würstel from a Würstelstand | 香肠摊的维也纳香肠 |
| `idea\|vienna\|Würstel from a Würstelstand\|note` | Try a Käsekrainer | 试试芝士爆浆香肠 |
| `idea\|vienna\|Goulash and a beer at a Beisl\|title` | Goulash and a beer at a Beisl | 小酒馆的古拉什和啤酒 |
| `idea\|vienna\|Falafel or fish at a Naschmarkt stall\|title` | Falafel or fish at a Naschmarkt stall | 纳旭市场摊位的炸豆丸子或鱼 |
| `idea\|vienna\|Grüner Veltliner and local plates in Dürnstein\|title` | Grüner Veltliner and local plates in Dürnstein | 杜恩施泰因的绿维特利纳和当地菜 |
| `idea\|vienna\|Wine and a buffet at a Grinzing Heuriger\|title` | Wine and a buffet at a Grinzing Heuriger | 格林津新酒馆的葡萄酒和自助菜 |
| `idea\|vienna\|Wine and a buffet at a Grinzing Heuriger\|note` | A pine branch means it's open | 门口挂着松枝就是在营业 |
| `idea\|vienna\|Wiener schnitzel with potato salad\|title` | Wiener schnitzel with potato salad | 维也纳炸肉排配土豆沙拉 |
| `idea\|vienna\|Wiener schnitzel with potato salad\|note` | The real one is veal | 正宗的用小牛肉 |
| `idea\|vienna\|Zwiebelrostbraten, beef with crispy onions\|title` | Zwiebelrostbraten, beef with crispy onions | 脆炸洋葱烤牛排 |
| `idea\|vienna\|Schweinsbraten, roast pork with dumplings\|title` | Schweinsbraten, roast pork with dumplings | 烤猪肉配团子 |
| `idea\|vienna\|Viennese classics at an Innere Stadt Beisl\|title` | Viennese classics at an Innere Stadt Beisl | 内城小酒馆的维也纳经典菜 |
| `idea\|marrakech\|Jardin Majorelle at opening\|title` | Jardin Majorelle at opening | 一开门就去马若雷勒花园 |
| `idea\|marrakech\|Jardin Majorelle at opening\|note` | Book a timed ticket online | 网上预订分时段门票 |
| `idea\|marrakech\|The medina's souks\|title` | The medina's souks | 老城的集市 |
| `idea\|marrakech\|Bahia Palace\|title` | Bahia Palace | 巴伊亚宫 |
| `idea\|marrakech\|Day trip to the Atlas Mountains\|title` | Day trip to the Atlas Mountains | 阿特拉斯山脉一日游 |
| `idea\|marrakech\|Day trip to the Atlas Mountains\|note` | Imlil or Ourika, about 90 minutes away | 伊姆利勒或乌里卡，约 90 分钟车程 |
| `idea\|marrakech\|Ben Youssef Madrasa\|title` | Ben Youssef Madrasa | 本·优素福神学院 |
| `idea\|marrakech\|Saadian Tombs\|title` | Saadian Tombs | 萨阿德王朝陵墓 |
| `idea\|marrakech\|Musée Yves Saint Laurent\|title` | Musée Yves Saint Laurent | 伊夫·圣罗兰博物馆 |
| `idea\|marrakech\|Hammam afternoon\|title` | Hammam afternoon | 在哈曼浴室泡一下午 |
| `idea\|marrakech\|Koutoubia Mosque's gardens\|title` | Koutoubia Mosque's gardens | 库图比亚清真寺花园 |
| `idea\|marrakech\|Le Jardin Secret\|title` | Le Jardin Secret | 秘密花园 |
| `idea\|marrakech\|El Badi Palace's ruins and storks\|title` | El Badi Palace's ruins and storks | 巴迪皇宫的遗址和白鹳 |
| `idea\|marrakech\|Jemaa el-Fna at dusk\|title` | Jemaa el-Fna at dusk | 黄昏时的德吉玛广场 |
| `idea\|marrakech\|Sunset camel ride in the Agafay desert\|title` | Sunset camel ride in the Agafay desert | 日落时在阿加菲沙漠骑骆驼 |
| `idea\|marrakech\|Mint tea on a rooftop over Jemaa el-Fna\|title` | Mint tea on a rooftop over Jemaa el-Fna | 在俯瞰德吉玛广场的屋顶喝薄荷茶 |
| `idea\|marrakech\|Msemen pancakes with honey and mint tea\|title` | Msemen pancakes with honey and mint tea | 摩洛哥方煎饼配蜂蜜和薄荷茶 |
| `idea\|marrakech\|Msemen pancakes with honey and mint tea\|note` | Square, flaky and buttery | 方形、酥脆、黄油香 |
| `idea\|marrakech\|Baghrir, the thousand-hole pancake\|title` | Baghrir, the thousand-hole pancake | 千孔煎饼 |
| `idea\|marrakech\|Fresh orange juice and a croissant at a café\|title` | Fresh orange juice and a croissant at a café | 咖啡馆的鲜榨橙汁和牛角包 |
| `idea\|marrakech\|Bessara, fava bean soup, from a medina stall\|title` | Bessara, fava bean soup, from a medina stall | 老城小摊的蚕豆浓汤 |
| `idea\|marrakech\|Coffee and pastries at a Guéliz café\|title` | Coffee and pastries at a Guéliz café | 盖利兹咖啡馆的咖啡和糕点 |
| `idea\|marrakech\|A tagine with lemon and olives\|title` | A tagine with lemon and olives | 柠檬橄榄塔吉锅 |
| `idea\|marrakech\|Couscous\|title` | Couscous | 库斯库斯 |
| `idea\|marrakech\|Couscous\|note` | Traditionally a Friday dish | 传统上周五吃 |
| `idea\|marrakech\|Grilled brochettes and salads at a grill\|title` | Grilled brochettes and salads at a grill | 烧烤店的烤肉串和沙拉 |
| `idea\|marrakech\|Tanjia and mechoui in Mechoui Alley\|note` | Slow-cooked beef and roast lamb | 慢炖牛肉和烤羊肉 |
| `idea\|marrakech\|Tagine on a terrace by the Saadian Tombs\|title` | Tagine on a terrace by the Saadian Tombs | 萨阿德王朝陵墓旁露台上的塔吉锅 |
| `idea\|marrakech\|Tagine at a Berber guesthouse in Imlil\|title` | Tagine at a Berber guesthouse in Imlil | 伊姆利勒柏柏尔民宿的塔吉锅 |
| `idea\|marrakech\|Tagine or couscous on a medina rooftop\|title` | Tagine or couscous on a medina rooftop | 老城屋顶上的塔吉锅或库斯库斯 |
| `idea\|marrakech\|Tagine or couscous on a medina rooftop\|note` | Go up for the sunset call to prayer | 上楼听日落时的宣礼声 |
| `idea\|marrakech\|Under the stars at an Agafay desert camp\|title` | Under the stars at an Agafay desert camp | 阿加菲沙漠营地的星空下 |
| `idea\|marrakech\|Under the stars at an Agafay desert camp\|note` | Camps arrange the transfer | 营地会安排接送 |
| `idea\|marrakech\|Food stalls on Jemaa el-Fna\|title` | Food stalls on Jemaa el-Fna | 德吉玛广场的小吃摊 |
| `idea\|marrakech\|Kefta tagine with eggs\|title` | Kefta tagine with eggs | 鸡蛋肉丸塔吉锅 |
| `idea\|new-york\|Brooklyn Bridge at sunrise\|title` | Brooklyn Bridge at sunrise | 日出时的布鲁克林大桥 |
| `idea\|new-york\|Statue of Liberty and Ellis Island\|title` | Statue of Liberty and Ellis Island | 自由女神像和埃利斯岛 |
| `idea\|new-york\|Statue of Liberty and Ellis Island\|note` | Book the ferry ahead | 提前预订渡轮 |
| `idea\|new-york\|Central Park walk\|title` | Central Park walk | 中央公园漫步 |
| `idea\|new-york\|The Met\|title` | The Met | 大都会艺术博物馆 |
| `idea\|new-york\|9/11 Memorial and Museum\|title` | 9/11 Memorial and Museum | 9·11 纪念馆与博物馆 |
| `idea\|new-york\|Tenement Museum on the Lower East Side\|title` | Tenement Museum on the Lower East Side | 下东区的移民公寓博物馆 |
| `idea\|new-york\|Tenement Museum on the Lower East Side\|note` | Guided tours only; book ahead | 只能跟团参观，需提前预订 |
| `idea\|new-york\|The High Line and Chelsea Market\|title` | The High Line and Chelsea Market | 高线公园和切尔西市场 |
| `idea\|new-york\|MoMA\|title` | MoMA | 现代艺术博物馆（MoMA） |
| `idea\|new-york\|Top of the Rock or the Empire State Building\|title` | Top of the Rock or the Empire State Building | 巨石之巅观景台或帝国大厦 |
| `idea\|new-york\|Washington Square Park and the Village\|title` | Washington Square Park and the Village | 华盛顿广场公园和格林威治村 |
| `idea\|new-york\|Sunset from DUMBO\|title` | Sunset from DUMBO | 在丹波看日落 |
| `idea\|new-york\|A Broadway show\|title` | A Broadway show | 看一场百老汇演出 |
| `idea\|new-york\|A Broadway show\|note` | TKTS sells same-day seats | TKTS 售票亭卖当天的票 |
| `idea\|new-york\|Rockefeller Center's tree and rink\|title` | Rockefeller Center's tree and rink | 洛克菲勒中心的圣诞树和溜冰场 |
| `idea\|new-york\|Times Square at night\|title` | Times Square at night | 夜晚的时代广场 |
| `idea\|new-york\|Jazz in Greenwich Village\|title` | Jazz in Greenwich Village | 格林威治村的爵士乐 |
| `idea\|new-york\|A bagel with lox and cream cheese\|title` | A bagel with lox and cream cheese | 熏三文鱼奶油奶酪贝果 |
| `idea\|new-york\|A bacon, egg and cheese from a bodega\|title` | A bacon, egg and cheese from a bodega | 街角小店的培根鸡蛋芝士三明治 |
| `idea\|new-york\|A bacon, egg and cheese from a bodega\|note` | On a roll, a New York staple | 夹在面包卷里，纽约人的日常 |
| `idea\|new-york\|Pancakes at a classic diner\|title` | Pancakes at a classic diner | 经典美式小馆的松饼 |
| `idea\|new-york\|Coffee and a pastry in DUMBO\|title` | Coffee and a pastry in DUMBO | 丹波的咖啡和糕点 |
| `idea\|new-york\|A New York slice or a bagel sandwich\|title` | A New York slice or a bagel sandwich | 纽约切片披萨或贝果三明治 |
| `idea\|new-york\|A New York slice or a bagel sandwich\|note` | Fold the slice | 把披萨对折着吃 |
| `idea\|new-york\|Chicken over rice from a halal cart\|title` | Chicken over rice from a halal cart | 清真餐车的鸡肉饭 |
| `idea\|new-york\|Chicken over rice from a halal cart\|note` | With white sauce and hot sauce | 淋上白酱和辣酱 |
| `idea\|new-york\|A hot dog from a street cart\|title` | A hot dog from a street cart | 街头小车的热狗 |
| `idea\|new-york\|Pastrami on rye at Katz's Delicatessen\|title` | Pastrami on rye at Katz's Delicatessen | 卡茨熟食店的黑麦熏牛肉三明治 |
| `idea\|new-york\|Pastrami on rye at Katz's Delicatessen\|note` | Since 1888; keep your ticket | 始于 1888 年；别弄丢小票 |
| `idea\|new-york\|Soup dumplings in Chinatown\|title` | Soup dumplings in Chinatown | 唐人街的小笼包 |
| `idea\|new-york\|Tacos or a lobster roll at Chelsea Market\|title` | Tacos or a lobster roll at Chelsea Market | 切尔西市场的塔可或龙虾卷 |
| `idea\|new-york\|Oysters at the Grand Central Oyster Bar, since 1913\|title` | Oysters at the Grand Central Oyster Bar, since 1913 | 中央车站生蚝吧的生蚝，始于 1913 年 |
| `idea\|new-york\|A mutton chop at Keens Steakhouse, since 1885\|note` | Book ahead | 建议提前预订 |
| `idea\|new-york\|The River Café's skyline view under the bridge\|note` | Book ahead; dress up | 需提前预订，着装稍正式 |
| `idea\|new-york\|Ramen at a noodle bar\|title` | Ramen at a noodle bar | 面馆的拉面 |
| `idea\|new-york\|Red-sauce Italian at a neighborhood joint\|title` | Red-sauce Italian at a neighborhood joint | 街坊小馆的美式红酱意大利菜 |
| `idea\|new-york\|A burger and a beer at an old tavern\|title` | A burger and a beer at an old tavern | 老酒馆的汉堡和啤酒 |
| `idea\|san-francisco\|Golden Gate Bridge at sunrise from Battery Spencer\|title` | Golden Gate Bridge at sunrise from Battery Spencer | 在斯潘塞炮台看金门大桥日出 |
| `idea\|san-francisco\|The Ferry Building's market\|title` | The Ferry Building's market | 渡轮大厦的市集 |
| `idea\|san-francisco\|Alcatraz\|title` | Alcatraz | 恶魔岛 |
| `idea\|san-francisco\|Alcatraz\|note` | Book ahead | 建议提前预订 |
| `idea\|san-francisco\|Muir Woods' redwoods\|title` | Muir Woods' redwoods | 缪尔森林的红杉 |
| `idea\|san-francisco\|Muir Woods' redwoods\|note` | Reserve parking or the shuttle | 需预约停车位或接驳车 |
| `idea\|san-francisco\|Day trip to Napa or Sonoma's wineries\|title` | Day trip to Napa or Sonoma's wineries | 纳帕或索诺马酒庄一日游 |
| `idea\|san-francisco\|Day trip to Napa or Sonoma's wineries\|note` | About an hour's drive north | 向北开车约一小时 |
| `idea\|san-francisco\|Cable car to Fisherman's Wharf\|title` | Cable car to Fisherman's Wharf | 坐叮当车去渔人码头 |
| `idea\|san-francisco\|Golden Gate Park and its gardens\|title` | Golden Gate Park and its gardens | 金门公园和园中花园 |
| `idea\|san-francisco\|Bike across the Golden Gate to Sausalito\|title` | Bike across the Golden Gate to Sausalito | 骑车过金门大桥到索萨利托 |
| `idea\|san-francisco\|Bike across the Golden Gate to Sausalito\|note` | Take the ferry back | 坐渡轮回来 |
| `idea\|san-francisco\|Chinatown and North Beach\|title` | Chinatown and North Beach | 唐人街和北滩 |
| `idea\|san-francisco\|Lands End trail\|title` | Lands End trail | 天涯海角步道 |
| `idea\|san-francisco\|Exploratorium on the Embarcadero\|title` | Exploratorium on the Embarcadero | 内河码头的探索馆 |
| `idea\|san-francisco\|Mission murals and Dolores Park\|title` | Mission murals and Dolores Park | 教会区壁画和多洛雷斯公园 |
| `idea\|san-francisco\|Sunset from Twin Peaks\|title` | Sunset from Twin Peaks | 在双子峰看日落 |
| `idea\|san-francisco\|Night view from Alamo Square\|title` | Night view from Alamo Square | 阿拉莫广场的夜景 |
| `idea\|san-francisco\|A morning bun and coffee at a bakery\|title` | A morning bun and coffee at a bakery | 面包店的肉桂晨卷和咖啡 |
| `idea\|san-francisco\|Dim sum at a Cantonese teahouse\|title` | Dim sum at a Cantonese teahouse | 粤式茶楼的点心 |
| `idea\|san-francisco\|Eggs and hash browns at a neighborhood diner\|title` | Eggs and hash browns at a neighborhood diner | 街坊小馆的鸡蛋和薯饼 |
| `idea\|san-francisco\|Coffee and pastries at the Ferry Building\|title` | Coffee and pastries at the Ferry Building | 渡轮大厦的咖啡和糕点 |
| `idea\|san-francisco\|A Mission-style burrito at a taquería\|title` | A Mission-style burrito at a taquería | 塔可店的教会区大卷饼 |
| `idea\|san-francisco\|A deli sandwich on Dutch crunch bread\|title` | A deli sandwich on Dutch crunch bread | 荷兰脆皮面包夹的熟食三明治 |
| `idea\|san-francisco\|A deli sandwich on Dutch crunch bread\|note` | A crackly Bay Area roll | 湾区特有的脆皮面包 |
| `idea\|san-francisco\|A burger with garlic fries\|title` | A burger with garlic fries | 汉堡配蒜香薯条 |
| `idea\|san-francisco\|Oysters at the Ferry Building\|title` | Oysters at the Ferry Building | 渡轮大厦的生蚝 |
| `idea\|san-francisco\|Clam chowder in a sourdough bowl at the Wharf\|title` | Clam chowder in a sourdough bowl at the Wharf | 渔人码头的酸面包碗蛤蜊浓汤 |
| `idea\|san-francisco\|Fish and chips on Sausalito's waterfront\|title` | Fish and chips on Sausalito's waterfront | 索萨利托海滨的炸鱼薯条 |
| `idea\|san-francisco\|A picnic from a wine-country deli\|title` | A picnic from a wine-country deli | 在葡萄酒乡熟食店买好野餐 |
| `idea\|san-francisco\|A picnic from a wine-country deli\|note` | Many wineries have picnic tables | 很多酒庄有野餐桌 |
| `idea\|san-francisco\|Cioppino, the fishermen's stew, in North Beach\|title` | Cioppino, the fishermen's stew, in North Beach | 北滩的意式渔夫海鲜汤 |
| `idea\|san-francisco\|Ramen at a noodle bar\|title` | Ramen at a noodle bar | 面馆的拉面 |
| `idea\|san-francisco\|Sushi at a neighborhood sushi bar\|title` | Sushi at a neighborhood sushi bar | 街坊寿司吧的寿司 |
| `idea\|san-francisco\|Seasonal plates at a California bistro\|title` | Seasonal plates at a California bistro | 加州小馆的时令菜 |
| `idea\|san-francisco\|Tacos and margaritas on Valencia Street\|title` | Tacos and margaritas on Valencia Street | 瓦伦西亚街的塔可和玛格丽特 |
| `idea\|san-francisco\|Seafood with a bay view in Sausalito\|title` | Seafood with a bay view in Sausalito | 索萨利托的海湾景观海鲜 |
| `idea\|toronto\|Sunrise ferry to the Toronto Islands\|title` | Sunrise ferry to the Toronto Islands | 坐清晨渡轮去多伦多群岛 |
| `idea\|toronto\|Royal Ontario Museum\|title` | Royal Ontario Museum | 皇家安大略博物馆 |
| `idea\|toronto\|Day trip to Niagara Falls\|title` | Day trip to Niagara Falls | 尼亚加拉瀑布一日游 |
| `idea\|toronto\|Day trip to Niagara Falls\|note` | About 90 minutes by car or train | 开车或坐火车约 90 分钟 |
| `idea\|toronto\|Art Gallery of Ontario\|title` | Art Gallery of Ontario | 安大略美术馆 |
| `idea\|toronto\|Kensington Market\|title` | Kensington Market | 肯辛顿市场 |
| `idea\|toronto\|St. Lawrence Market's food hall\|title` | St. Lawrence Market's food hall | 圣劳伦斯市场的美食大厅 |
| `idea\|toronto\|CN Tower's EdgeWalk or deck\|title` | CN Tower's EdgeWalk or deck | 加拿大国家电视塔的高空漫步或观景台 |
| `idea\|toronto\|Distillery District\|title` | Distillery District | 酿酒厂区 |
| `idea\|toronto\|Harbourfront walk\|title` | Harbourfront walk | 湖滨区漫步 |
| `idea\|toronto\|Casa Loma\|title` | Casa Loma | 卡萨罗马城堡 |
| `idea\|toronto\|Sunset from the Toronto Islands\|title` | Sunset from the Toronto Islands | 在多伦多群岛看日落 |
| `idea\|toronto\|A show in the Entertainment District\|title` | A show in the Entertainment District | 在娱乐区看一场演出 |
| `idea\|toronto\|A Raptors or Leafs game\|title` | A Raptors or Leafs game | 看猛龙队或枫叶队比赛 |
| `idea\|toronto\|Pastries and coffee at St. Lawrence Market\|title` | Pastries and coffee at St. Lawrence Market | 圣劳伦斯市场的糕点和咖啡 |
| `idea\|toronto\|A double-double at Tim Hortons\|note` | Coffee with two creams, two sugars | 加两份奶、两份糖的咖啡 |
| `idea\|toronto\|Pancakes with Ontario maple syrup at a diner\|title` | Pancakes with Ontario maple syrup at a diner | 小馆的松饼配安大略枫糖浆 |
| `idea\|toronto\|A butter tart and coffee at a bakery\|title` | A butter tart and coffee at a bakery | 面包房的黄油挞和咖啡 |
| `idea\|toronto\|Coffee and a pastry in Kensington Market\|title` | Coffee and a pastry in Kensington Market | 肯辛顿市场的咖啡和糕点 |
| `idea\|toronto\|A peameal bacon sandwich at St. Lawrence Market\|title` | A peameal bacon sandwich at St. Lawrence Market | 圣劳伦斯市场的豌豆粉培根三明治 |
| `idea\|toronto\|Poutine at a chip truck or diner\|title` | Poutine at a chip truck or diner | 薯条车或小馆的肉汁奶酪薯条 |
| `idea\|toronto\|Poutine at a chip truck or diner\|note` | Fries, cheese curds and gravy | 薯条、奶酪粒和肉汁 |
| `idea\|toronto\|Jerk chicken and a roti at a Caribbean takeout\|title` | Jerk chicken and a roti at a Caribbean takeout | 加勒比外卖店的牙买加烤鸡和罗蒂饼 |
| `idea\|toronto\|A shawarma wrap from a Middle Eastern shop\|title` | A shawarma wrap from a Middle Eastern shop | 中东小店的沙威玛卷饼 |
| `idea\|toronto\|Dim sum on Spadina in Chinatown\|title` | Dim sum on Spadina in Chinatown | 唐人街士巴丹拿道的点心 |
| `idea\|toronto\|A street-meat hot dog from a downtown cart\|title` | A street-meat hot dog from a downtown cart | 市中心街头小车的热狗 |
| `idea\|toronto\|A table over the Horseshoe Falls at Table Rock\|title` | A table over the Horseshoe Falls at Table Rock | 桌岩餐厅俯瞰马蹄瀑布的餐桌 |
| `idea\|toronto\|Hand-pulled noodles and dumplings in Chinatown\|title` | Hand-pulled noodles and dumplings in Chinatown | 唐人街的手工拉面和饺子 |
| `idea\|toronto\|Butter chicken and naan at an Indian restaurant\|title` | Butter chicken and naan at an Indian restaurant | 印度餐厅的黄油鸡和馕 |
| `idea\|toronto\|Pho at a Vietnamese noodle house\|title` | Pho at a Vietnamese noodle house | 越南粉店的河粉 |
| `idea\|toronto\|A burger and an Ontario craft beer at a pub\|title` | A burger and an Ontario craft beer at a pub | 酒吧的汉堡和安大略精酿啤酒 |
| `idea\|toronto\|Craft beer and pub plates in the Distillery District\|title` | Craft beer and pub plates in the Distillery District | 酿酒厂区的精酿啤酒和酒馆小吃 |
| `idea\|toronto\|A steakhouse on King Street West\|title` | A steakhouse on King Street West | 西国王街的牛排馆 |
| `idea\|buenos-aires\|Puerto Madero at sunrise\|title` | Puerto Madero at sunrise | 日出时的马德罗港 |
| `idea\|buenos-aires\|Recoleta Cemetery\|title` | Recoleta Cemetery | 雷科莱塔公墓 |
| `idea\|buenos-aires\|Plaza de Mayo and the Casa Rosada\|title` | Plaza de Mayo and the Casa Rosada | 五月广场和玫瑰宫 |
| `idea\|buenos-aires\|Day trip to the Tigre Delta\|title` | Day trip to the Tigre Delta | 蒂格雷三角洲一日游 |
| `idea\|buenos-aires\|Day trip to the Tigre Delta\|note` | An hour by train, then a boat | 坐一小时火车，再换船 |
| `idea\|buenos-aires\|Teatro Colón tour\|title` | Teatro Colón tour | 参观科隆剧院 |
| `idea\|buenos-aires\|El Ateneo, a bookshop in an old theatre\|title` | El Ateneo, a bookshop in an old theatre | 雅典人书店，开在老剧院里 |
| `idea\|buenos-aires\|Café Tortoni, the city's oldest café\|title` | Café Tortoni, the city's oldest café | 托尔托尼：全城最老的咖啡馆 |
| `idea\|buenos-aires\|La Boca's Caminito\|title` | La Boca's Caminito | 博卡的卡米尼托小街 |
| `idea\|buenos-aires\|La Boca's Caminito\|note` | Stick to Caminito's streets | 别走出卡米尼托一带 |
| `idea\|buenos-aires\|San Telmo's Sunday fair\|title` | San Telmo's Sunday fair | 圣特尔莫的周日市集 |
| `idea\|buenos-aires\|San Telmo's Sunday fair\|note` | Sundays | 仅周日 |
| `idea\|buenos-aires\|Palermo's parks and rose garden\|title` | Palermo's parks and rose garden | 巴勒莫的公园和玫瑰园 |
| `idea\|buenos-aires\|MALBA museum\|title` | MALBA museum | 拉美艺术博物馆（MALBA） |
| `idea\|buenos-aires\|Jacarandas in bloom in Palermo's parks\|title` | Jacarandas in bloom in Palermo's parks | 巴勒莫公园里盛开的蓝花楹 |
| `idea\|buenos-aires\|A tango show\|title` | A tango show | 看一场探戈表演 |
| `idea\|buenos-aires\|Late-night bars in Palermo Soho\|title` | Late-night bars in Palermo Soho | 巴勒莫苏荷区的深夜酒吧 |
| `idea\|buenos-aires\|Medialunas and café con leche at a café\|title` | Medialunas and café con leche at a café | 咖啡馆的阿根廷小牛角包和牛奶咖啡 |
| `idea\|buenos-aires\|A tostado of ham and cheese at a café\|title` | A tostado of ham and cheese at a café | 咖啡馆的火腿芝士烤三明治 |
| `idea\|buenos-aires\|Facturas from a panadería\|title` | Facturas from a panadería | 面包店的阿根廷酥点 |
| `idea\|buenos-aires\|Facturas from a panadería\|note` | Pastries filled with dulce de leche | 酥点里夹着牛奶焦糖酱 |
| `idea\|buenos-aires\|Specialty coffee and pastries in Palermo\|title` | Specialty coffee and pastries in Palermo | 巴勒莫的精品咖啡和糕点 |
| `idea\|buenos-aires\|Empanadas from a neighborhood shop\|title` | Empanadas from a neighborhood shop | 街坊小店的阿根廷馅饼 |
| `idea\|buenos-aires\|Empanadas from a neighborhood shop\|note` | Try the knife-cut beef ones | 试试手切牛肉馅的 |
| `idea\|buenos-aires\|Choripán from a street grill\|title` | Choripán from a street grill | 街头烤摊的香肠面包 |
| `idea\|buenos-aires\|Choripán from a street grill\|note` | Sausage in bread with chimichurri | 面包夹香肠配阿根廷青酱 |
| `idea\|buenos-aires\|Milanesa with fries at a bodegón\|title` | Milanesa with fries at a bodegón | 老派小馆的米兰式炸肉排配薯条 |
| `idea\|buenos-aires\|Fugazzeta at Pizzería Güerrín on Corrientes\|note` | Eat it standing at the counter | 站在柜台边吃 |
| `idea\|buenos-aires\|Food stalls in the Mercado de San Telmo\|title` | Food stalls in the Mercado de San Telmo | 圣特尔莫市场的小吃摊 |
| `idea\|buenos-aires\|A menú ejecutivo at a Palermo bistro\|title` | A menú ejecutivo at a Palermo bistro | 巴勒莫小馆的商务套餐 |
| `idea\|buenos-aires\|A menú ejecutivo at a Palermo bistro\|note` | A set main, drink and dessert | 含主菜、饮料和甜点 |
| `idea\|buenos-aires\|Bife de chorizo at a parrilla\|title` | Bife de chorizo at a parrilla | 烤肉馆的阿根廷西冷牛排 |
| `idea\|buenos-aires\|Sorrentinos or ñoquis at a bodegón\|note` | Ñoquis on the 29th, for luck | 每月 29 日吃土豆团子，图个好运 |
| `idea\|buenos-aires\|Malbec and a picada of cheese and salami\|title` | Malbec and a picada of cheese and salami | 马尔贝克葡萄酒配奶酪萨拉米拼盘 |
| `idea\|buenos-aires\|A Palermo Soho parrilla\|title` | A Palermo Soho parrilla | 巴勒莫苏荷区的烤肉馆 |
| `idea\|buenos-aires\|A Palermo Soho parrilla\|note` | Book ahead at the famous ones | 名店建议提前预订 |
| `idea\|buenos-aires\|Old-school bodegón dishes in San Telmo\|title` | Old-school bodegón dishes in San Telmo | 圣特尔莫的老派家常菜 |
| `idea\|buenos-aires\|Steak or seafood on Puerto Madero's docks\|title` | Steak or seafood on Puerto Madero's docks | 马德罗港码头的牛排或海鲜 |

