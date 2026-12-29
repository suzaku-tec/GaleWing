select * from feed f
where
exists (
	select * from agent_feed af
	where af.recommended = true
	and f."uuid" = af.feed_id
	and f.link = af.link
	and af.agent_id = /*agentId*/'a572c116-a872-4be2-93df-ee9fe8f35698'
)
and f.readed = false
