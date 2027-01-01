DELETE FROM agent_feed af
WHERE created_at < /*elapsedDays*/30
exists(
select * from feed f
where af.feed_id = f.uuid
and f.link = af.link
and f.publisheddate <= /*elapsedDays*/'2020/01/01'
)
