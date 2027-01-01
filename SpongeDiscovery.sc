// Lists the sponges that announce themselves on the network with
// /sponge/hello (firmware protocol version 1).
//
// SpongeDiscovery.list;      // listen for 2 seconds, then post what was found
// SpongeDiscovery.list(5);
//
// A sponge only says hello while no computer is subscribed to it.
SpongeDiscovery {
	*list { |duration = 2, port = 50501|
		var found = Dictionary.new;
		var func = OSCFunc({ |msg, time, addr|
			found[msg[1].asString] = [addr.ip, msg[2]];
		}, "/sponge/hello", recvPort: port);
		"Listening for sponges for % s...".format(duration).postln;
		SystemClock.sched(duration, {
			func.free;
			found.isEmpty.if({
				"No sponge found. (A sponge doesn't say hello while a computer is subscribed to it.)".postln;
			},{
				found.keysValuesDo({ |mac, info|
					"%  %  (protocol %)".format(mac, info[0], info[1]).postln;
				});
			});
			nil
		});
	}
}
