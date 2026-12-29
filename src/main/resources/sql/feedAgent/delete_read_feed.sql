delete from agent_feed af
where exists(
    select * from feed f
   	where f."uuid" = af.feed_id
   	and f.link = af.link
   	and f.readed
)